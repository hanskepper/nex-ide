// ============================================================
// NEX IDE - Services (Supabase, GitHub, Storage)
// ============================================================

import { createClient, SupabaseClient } from '@supabase/supabase-js';
import { Octokit } from '@octokit/rest';
import { logger } from '../utils/Utils.js';

const SUPABASE_URL = process.env.SUPABASE_URL ?? '';
const SUPABASE_SERVICE_ROLE_KEY = process.env.SUPABASE_SERVICE_ROLE_KEY ?? '';
const GITHUB_BUILD_TOKEN = process.env.GITHUB_BUILD_TOKEN ?? '';

if (!SUPABASE_URL || !SUPABASE_SERVICE_ROLE_KEY) {
  logger.warn('Supabase env vars missing — backend may not work');
}

if (!GITHUB_BUILD_TOKEN) {
  logger.warn('GITHUB_BUILD_TOKEN missing — builds will not work');
}

export const supabase: SupabaseClient = createClient(
  SUPABASE_URL,
  SUPABASE_SERVICE_ROLE_KEY,
  {
    auth: {
      persistSession: false,
      autoRefreshToken: false,
      detectSessionInUrl: false,
    },
  }
);

export const octokit = new Octokit({
  auth: GITHUB_BUILD_TOKEN,
});

export const GITHUB_OWNER = process.env.GITHUB_OWNER ?? 'hanskepper';
export const GITHUB_REPO_FOR_BUILDS =
  process.env.GITHUB_REPO_FOR_BUILDS ?? 'nex-builds-temp';
export const WEBHOOK_SECRET = process.env.WEBHOOK_SECRET ?? '';
export const NEX_BACKEND_URL = process.env.NEX_BACKEND_URL ?? '';

export const STORAGE_BUCKETS = {
  PROJECTS: 'nex-projects',
  ARTIFACTS: 'nex-artifacts',
  AVATARS: 'nex-avatars',
} as const;

export async function uploadToStorage(
  bucket: string,
  path: string,
  data: Buffer | Uint8Array | string,
  contentType = 'application/octet-stream'
): Promise<string | null> {
  const { data: uploaded, error } = await supabase.storage
    .from(bucket)
    .upload(path, data as any, {
      contentType,
      upsert: true,
    });

  if (error) {
    logger.error(`Storage upload failed: ${error.message}`);
    return null;
  }
  return uploaded?.path ?? null;
}

export async function createSignedUrl(
  bucket: string,
  path: string,
  expiresInSeconds = 300
): Promise<string | null> {
  const { data, error } = await supabase.storage
    .from(bucket)
    .createSignedUrl(path, expiresInSeconds);

  if (error) {
    logger.error(`Signed URL failed: ${error.message}`);
    return null;
  }
  return data?.signedUrl ?? null;
}

export async function deleteFromStorage(
  bucket: string,
  paths: string[]
): Promise<boolean> {
  const { error } = await supabase.storage.from(bucket).remove(paths);
  if (error) {
    logger.error(`Storage delete failed: ${error.message}`);
    return false;
  }
  return true;
}

export async function ensureGitHubRepoExists(repoName: string): Promise<boolean> {
  try {
    await octokit.repos.get({
      owner: GITHUB_OWNER,
      repo: repoName,
    });
    return true;
  } catch (err: any) {
    if (err.status === 404) {
      try {
        await octokit.repos.createForAuthenticatedUser({
          name: repoName,
          private: true,
          auto_init: true,
        });
        logger.info(`GitHub repo created: ${repoName}`);
        return true;
      } catch (createErr) {
        logger.error('Failed to create GitHub repo', createErr);
        return false;
      }
    }
    logger.error('GitHub repo check failed', err);
    return false;
  }
}
