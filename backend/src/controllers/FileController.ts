// ============================================================
// NEX IDE - FileController
// ============================================================

import { Response } from 'express';
import { supabase } from '../services/Services.js';
import { AuthenticatedRequest } from '../middlewares/Middlewares.js';
import { logger, CONSTANTS, sanitizeFileName } from '../utils/Utils.js';

export async function listFiles(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const projectId = req.params.projectId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  // Vérifie l'ownership
  const { data: project } = await supabase
    .from('projects')
    .select('id')
    .eq('id', projectId)
    .eq('owner_id', userId)
    .single();

  if (!project) return res.status(404).json({ error: 'Project not found' });

  const { data, error } = await supabase
    .from('project_files')
    .select('*')
    .eq('project_id', projectId)
    .order('file_path', { ascending: true });

  if (error) {
    logger.error('listFiles failed', error);
    return res.status(500).json({ error: error.message });
  }

  res.json({ files: data ?? [] });
}

export async function getFile(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const { projectId, fileId } = req.params;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data: project } = await supabase
    .from('projects')
    .select('id')
    .eq('id', projectId)
    .eq('owner_id', userId)
    .single();

  if (!project) return res.status(404).json({ error: 'Project not found' });

  const { data, error } = await supabase
    .from('project_files')
    .select('*')
    .eq('id', fileId)
    .eq('project_id', projectId)
    .single();

  if (error || !data) {
    return res.status(404).json({ error: 'File not found' });
  }

  res.json({ file: data });
}

export async function createFile(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const projectId = req.params.projectId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { file_path, content, is_directory } = req.body;

  if (!file_path) {
    return res.status(400).json({ error: 'file_path required' });
  }

  const { data: project } = await supabase
    .from('projects')
    .select('id')
    .eq('id', projectId)
    .eq('owner_id', userId)
    .single();

  if (!project) return res.status(404).json({ error: 'Project not found' });

  const { data, error } = await supabase
    .from('project_files')
    .upsert(
      {
        project_id: projectId,
        file_path,
        content: content ?? '',
        is_directory: is_directory ?? false,
      },
      { onConflict: 'project_id,file_path' }
    )
    .select()
    .single();

  if (error) {
    logger.error('createFile failed', error);
    return res.status(500).json({ error: error.message });
  }

  res.status(201).json({ file: data });
}

export async function updateFile(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const { projectId, fileId } = req.params;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { content, file_path, is_directory } = req.body;

  if (content && content.length > CONSTANTS.MAX_FILE_SIZE_BYTES) {
    return res.status(413).json({ error: 'File too large' });
  }

  const { data: project } = await supabase
    .from('projects')
    .select('id')
    .eq('id', projectId)
    .eq('owner_id', userId)
    .single();

  if (!project) return res.status(404).json({ error: 'Project not found' });

  const updates: Record<string, unknown> = {};
  if (content !== undefined) updates.content = content;
  if (file_path !== undefined) updates.file_path = file_path;
  if (is_directory !== undefined) updates.is_directory = is_directory;

  const { data, error } = await supabase
    .from('project_files')
    .update(updates)
    .eq('id', fileId)
    .eq('project_id', projectId)
    .select()
    .single();

  if (error) {
    logger.error('updateFile failed', error);
    return res.status(500).json({ error: error.message });
  }

  res.json({ file: data });
}

export async function deleteFile(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const { projectId, fileId } = req.params;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data: project } = await supabase
    .from('projects')
    .select('id')
    .eq('id', projectId)
    .eq('owner_id', userId)
    .single();

  if (!project) return res.status(404).json({ error: 'Project not found' });

  const { error } = await supabase
    .from('project_files')
    .delete()
    .eq('id', fileId)
    .eq('project_id', projectId);

  if (error) {
    logger.error('deleteFile failed', error);
    return res.status(500).json({ error: error.message });
  }

  res.json({ success: true });
}
