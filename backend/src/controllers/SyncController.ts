// ============================================================
// NEX IDE - SyncController
// ============================================================

import { Response } from 'express';
import { supabase } from '../services/Services.js';
import { AuthenticatedRequest } from '../middlewares/Middlewares.js';
import { logger } from '../utils/Utils.js';

export async function pushSyncOperations(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const projectId = req.params.projectId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { operations } = req.body;
  if (!Array.isArray(operations)) {
    return res.status(400).json({ error: 'operations must be an array' });
  }

  // Vérifie ownership
  const { data: project } = await supabase
    .from('projects')
    .select('id')
    .eq('id', projectId)
    .eq('owner_id', userId)
    .single();

  if (!project) return res.status(404).json({ error: 'Project not found' });

  let applied = 0;
  for (const op of operations) {
    try {
      await supabase.from('sync_operations').insert({
        project_id: projectId,
        device_id: op.device_id ?? null,
        operation_type: op.operation_type,
        file_path: op.file_path,
        payload: op.payload ?? null,
      });

      if (op.operation_type === 'CREATE' || op.operation_type === 'UPDATE') {
        await supabase
          .from('project_files')
          .upsert(
            {
              project_id: projectId,
              file_path: op.file_path,
              content: op.payload?.content ?? '',
            },
            { onConflict: 'project_id,file_path' }
          );
      } else if (op.operation_type === 'DELETE') {
        await supabase
          .from('project_files')
          .delete()
          .eq('project_id', projectId)
          .eq('file_path', op.file_path);
      }

      applied++;
    } catch (err) {
      logger.warn(`Sync op failed: ${op.file_path}`, err);
    }
  }

  res.json({ applied, total: operations.length });
}

export async function pullSyncOperations(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const projectId = req.params.projectId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const since = req.query.since as string | undefined;

  const { data: project } = await supabase
    .from('projects')
    .select('id')
    .eq('id', projectId)
    .eq('owner_id', userId)
    .single();

  if (!project) return res.status(404).json({ error: 'Project not found' });

  let query = supabase
    .from('sync_operations')
    .select('*')
    .eq('project_id', projectId)
    .order('created_at', { ascending: true });

  if (since) {
    query = query.gte('created_at', since);
  }

  const { data, error } = await query;
  if (error) return res.status(500).json({ error: error.message });

  res.json({ operations: data ?? [] });
}

export async function listConflicts(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const projectId = req.params.projectId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data: project } = await supabase
    .from('projects')
    .select('id')
    .eq('id', projectId)
    .eq('owner_id', userId)
    .single();

  if (!project) return res.status(404).json({ error: 'Project not found' });

  const { data, error } = await supabase
    .from('sync_conflicts')
    .select('*')
    .eq('project_id', projectId)
    .eq('resolved', false);

  if (error) return res.status(500).json({ error: error.message });

  res.json({ conflicts: data ?? [] });
}

export async function resolveConflict(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const conflictId = req.params.id;
  const { resolution } = req.body; // 'LOCAL' | 'REMOTE'
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  if (!['LOCAL', 'REMOTE'].includes(resolution)) {
    return res.status(400).json({ error: 'resolution must be LOCAL or REMOTE' });
  }

  const { data: conflict } = await supabase
    .from('sync_conflicts')
    .select('*, projects!inner(owner_id)')
    .eq('id', conflictId)
    .single();

  if (!conflict || (conflict as any).projects?.owner_id !== userId) {
    return res.status(403).json({ error: 'Forbidden' });
  }

  const winner =
    resolution === 'LOCAL'
      ? conflict.local_version
      : conflict.remote_version;

  await supabase
    .from('project_files')
    .upsert(
      {
        project_id: conflict.project_id,
        file_path: conflict.file_path,
        content: winner ?? '',
      },
      { onConflict: 'project_id,file_path' }
    );

  await supabase
    .from('sync_conflicts')
    .update({ resolved: true })
    .eq('id', conflictId);

  res.json({ success: true });
}
