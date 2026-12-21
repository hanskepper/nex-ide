// ============================================================
// NEX IDE - ArtifactController
// ============================================================

import { Response } from 'express';
import { supabase } from '../services/Services.js';
import { AuthenticatedRequest } from '../middlewares/Middlewares.js';
import {
  listArtifacts,
  getSignedDownloadUrl,
} from '../artifact-manager/ArtifactManager.js';
import { logger } from '../utils/Utils.js';

export async function getArtifacts(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const buildId = req.params.buildId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  // Vérifie ownership du build
  const { data: build } = await supabase
    .from('builds')
    .select('*, projects!inner(owner_id)')
    .eq('id', buildId)
    .single();

  if (!build || (build as any).projects?.owner_id !== userId) {
    return res.status(403).json({ error: 'Forbidden' });
  }

  const artifacts = await listArtifacts(buildId);
  res.json({ artifacts });
}

export async function downloadArtifact(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const artifactId = req.params.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data: artifact } = await supabase
    .from('build_artifacts')
    .select('*, builds!inner(projects!inner(owner_id))')
    .eq('id', artifactId)
    .single();

  if (!artifact) return res.status(404).json({ error: 'Artifact not found' });

  const ownerId = (artifact as any).builds?.projects?.owner_id;
  if (ownerId !== userId) {
    return res.status(403).json({ error: 'Forbidden' });
  }

  const signedUrl = await getSignedDownloadUrl(artifactId);
  if (!signedUrl) {
    logger.error('Failed to generate signed URL');
    return res.status(500).json({ error: 'Failed to generate download URL' });
  }

  res.json({
    url: signedUrl,
    file_name: artifact.file_name,
    file_size: artifact.file_size,
    expires_in: 300,
  });
}

export async function recordArtifactHandler(req: AuthenticatedRequest, res: Response) {
  const { build_id, file_name, file_size, file_hash, storage_path } = req.body;

  if (!build_id || !file_name || !storage_path) {
    return res.status(400).json({
      error: 'build_id, file_name, storage_path required',
    });
  }

  const { data, error } = await supabase
    .from('build_artifacts')
    .insert({
      build_id,
      file_name,
      file_size: file_size ?? null,
      file_hash: file_hash ?? null,
      storage_path,
    })
    .select()
    .single();

  if (error) {
    logger.error('recordArtifactHandler failed', error);
    return res.status(500).json({ error: error.message });
  }

  res.status(201).json({ artifact: data });
}

export async function deleteArtifact(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const artifactId = req.params.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data: artifact } = await supabase
    .from('build_artifacts')
    .select('*, builds!inner(projects!inner(owner_id))')
    .eq('id', artifactId)
    .single();

  if (!artifact) return res.status(404).json({ error: 'Artifact not found' });

  const ownerId = (artifact as any).builds?.projects?.owner_id;
  if (ownerId !== userId) {
    return res.status(403).json({ error: 'Forbidden' });
  }

  const { error } = await supabase
    .from('build_artifacts')
    .delete()
    .eq('id', artifactId);

  if (error) {
    return res.status(500).json({ error: error.message });
  }

  res.json({ success: true });
}
