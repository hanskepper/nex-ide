// ============================================================
// NEX IDE - Workers (queue, retry, cleanup)
// ============================================================

import { supabase, STORAGE_BUCKETS, deleteFromStorage } from '../services/Services.js';
import { deleteExpiredArtifacts } from '../artifact-manager/ArtifactManager.js';
import { updateBuildStatus } from '../build-orchestrator/Orchestrator.js';
import { logger, sleep } from '../utils/Utils.js';

const MAX_RETRIES = 3;
const RETRY_DELAY_MS = 2000;

export async function processBuildQueue(): Promise<number> {
  const { data: queued, error } = await supabase
    .from('builds')
    .select('*')
    .eq('status', 'QUEUED')
    .order('created_at', { ascending: true })
    .limit(5);

  if (error || !queued) return 0;

  let processed = 0;
  for (const build of queued) {
    try {
      await updateBuildStatus(build.id, 'PREPARING');
      processed++;
    } catch (err) {
      logger.error(`Failed to process build ${build.id}`, err);
      await updateBuildStatus(build.id, 'FAILED');
    }
  }

  return processed;
}

export async function retryFailedBuilds(): Promise<number> {
  const cutoff = new Date(Date.now() - 5 * 60 * 1000).toISOString();

  const { data: failed, error } = await supabase
    .from('builds')
    .select('id')
    .eq('status', 'FAILED')
    .gte('created_at', cutoff);

  if (error || !failed) return 0;

  for (const build of failed) {
    await updateBuildStatus(build.id, 'QUEUED');
  }

  return failed.length;
}

export async function cleanupOldBuilds(): Promise<number> {
  const cutoff = new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString();

  const { data: oldBuilds, error } = await supabase
    .from('builds')
    .select('id')
    .in('status', ['COMPLETED', 'FAILED', 'CANCELLED'])
    .lt('created_at', cutoff);

  if (error || !oldBuilds) return 0;

  let deleted = 0;
  for (const build of oldBuilds) {
    const { error: delErr } = await supabase
      .from('builds')
      .delete()
      .eq('id', build.id);

    if (!delErr) deleted++;
  }

  return deleted;
}

export async function cleanupOrphanArtifacts(): Promise<number> {
  const { data: artifacts, error } = await supabase
    .from('build_artifacts')
    .select('id, storage_path, build_id');

  if (error || !artifacts) return 0;

  let removed = 0;
  for (const artifact of artifacts) {
    const { data: build } = await supabase
      .from('builds')
      .select('id')
      .eq('id', artifact.build_id)
      .single();

    if (!build) {
      await deleteFromStorage(STORAGE_BUCKETS.ARTIFACTS, [artifact.storage_path]);
      await supabase.from('build_artifacts').delete().eq('id', artifact.id);
      removed++;
    }
  }

  return removed;
}

export async function runPeriodicCleanup(): Promise<void> {
  try {
    logger.info('Running periodic cleanup...');

    const expired = await deleteExpiredArtifacts();
    const oldBuilds = await cleanupOldBuilds();
    const orphans = await cleanupOrphanArtifacts();

    logger.info(
      `Cleanup complete: ${expired} artifacts, ${oldBuilds} builds, ${orphans} orphans removed`
    );
  } catch (err) {
    logger.error('Periodic cleanup failed', err);
  }
}

export async function processWithRetry<T>(
  task: () => Promise<T>
): Promise<T | null> {
  for (let i = 0; i < MAX_RETRIES; i++) {
    try {
      return await task();
    } catch (err) {
      logger.warn(`Task failed (attempt ${i + 1}/${MAX_RETRIES})`, err);
      if (i < MAX_RETRIES - 1) {
        await sleep(RETRY_DELAY_MS * (i + 1));
      }
    }
  }
  return null;
}
