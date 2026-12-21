// ============================================================
// NEX IDE - Gestion des artifacts (APK/AAB)
// ============================================================

import { supabase, STORAGE_BUCKETS, createSignedUrl } from '../services/Services.js';
import {
  BuildArtifact,
  ArtifactRetentionPolicy,
} from '../types/Types.js';
import { logger } from '../utils/Utils.js';

export async function listArtifacts(buildId: string): Promise<BuildArtifact[]> {
  const { data, error } = await supabase
    .from('build_artifacts')
    .select('*')
    .eq('build_id', buildId)
    .order('created_at', { ascending: false });

  if (error) {
    logger.error('listArtifacts failed', error);
    return [];
  }
  return data ?? [];
}

export async function getSignedDownloadUrl(
  artifactId: string
): Promise<string | null> {
  const { data, error } = await supabase
    .from('build_artifacts')
    .select('*')
    .eq('id', artifactId)
    .single();

  if (error || !data) {
    logger.error('Artifact not found', error);
    return null;
  }

  const artifact = data as BuildArtifact;
  return createSignedUrl(STORAGE_BUCKETS.ARTIFACTS, artifact.storage_path, 300);
}

export async function recordArtifact(
  buildId: string,
  fileName: string,
  fileSize: number,
  fileHash: string,
  storagePath: string
): Promise<BuildArtifact | null> {
  const { data, error } = await supabase
    .from('build_artifacts')
    .insert({
      build_id: buildId,
      file_name: fileName,
      file_size: fileSize,
      file_hash: fileHash,
      storage_path: storagePath,
    })
    .select()
    .single();

  if (error) {
    logger.error('recordArtifact failed', error);
    return null;
  }
  return data as BuildArtifact;
}

export async function validateArtifact(
  fileName: string,
  fileSize: number
): Promise<{ valid: boolean; reason?: string }> {
  if (!fileName.endsWith('.apk') && !fileName.endsWith('.aab')) {
    return { valid: false, reason: 'Invalid file extension' };
  }

  const MAX_SIZE = 200 * 1024 * 1024;
  if (fileSize > MAX_SIZE) {
    return { valid: false, reason: 'File too large' };
  }

  if (fileSize <= 0) {
    return { valid: false, reason: 'Empty file' };
  }

  return { valid: true };
}

export async function applyRetentionPolicy(
  projectId: string
): Promise<number> {
  const { data, error } = await supabase
    .from('artifact_retention_policies')
    .select('*')
    .eq('project_id', projectId)
    .single();

  if (error || !data) {
    return 30;
  }

  return (data as ArtifactRetentionPolicy).retention_days ?? 30;
}

export async function deleteExpiredArtifacts(): Promise<number> {
  const { data: builds, error } = await supabase
    .from('builds')
    .select('id, completed_at, project_id')
    .eq('status', 'COMPLETED');

  if (error || !builds) return 0;

  let deleted = 0;
  for (const build of builds) {
    const retentionDays = await applyRetentionPolicy(build.project_id);
    if (!build.completed_at) continue;

    const completedAt = new Date(build.completed_at).getTime();
    const expiryTime = completedAt + retentionDays * 24 * 60 * 60 * 1000;

    if (Date.now() > expiryTime) {
      const { error: delError } = await supabase
        .from('build_artifacts')
        .delete()
        .eq('build_id', build.id);

      if (!delError) deleted++;
    }
  }

  return deleted;
}
