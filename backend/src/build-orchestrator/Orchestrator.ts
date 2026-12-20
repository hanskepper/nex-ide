// ============================================================
// NEX IDE - Orchestrateur de build (GitHub Actions)
// ============================================================

import {
  supabase,
  octokit,
  GITHUB_OWNER,
  GITHUB_REPO_FOR_BUILDS,
  NEX_BACKEND_URL,
  ensureGitHubRepoExists,
} from '../services/Services.js';
import {
  Build,
  BuildType,
  GitHubWorkflowInputs,
  Project,
  ProjectFile,
} from '../types/Types.js';
import { logger, retry } from '../utils/Utils.js';

const WORKFLOW_FILE = 'android-build.yml';

export async function triggerBuild(
  projectId: string,
  buildType: BuildType,
  userId: string
): Promise<Build | null> {
  const { data: project, error: pErr } = await supabase
    .from('projects')
    .select('*')
    .eq('id', projectId)
    .single();

  if (pErr || !project) {
    logger.error('Project not found', pErr);
    return null;
  }

  const { data: build, error: bErr } = await supabase
    .from('builds')
    .insert({
      project_id: projectId,
      build_type: buildType,
      status: 'QUEUED',
      triggered_by: userId,
    })
    .select()
    .single();

  if (bErr || !build) {
    logger.error('Failed to create build', bErr);
    return null;
  }

  // Lance le workflow GitHub en arrière-plan
  dispatchToGitHub(build.id, project as Project, buildType).catch((err) =>
    logger.error('GitHub dispatch failed', err)
  );

  return build as Build;
}

async function dispatchToGitHub(
  buildId: string,
  project: Project,
  buildType: BuildType
): Promise<void> {
  const repoName = GITHUB_REPO_FOR_BUILDS;
  const branch = `build-${buildId}`;

  const repoExists = await ensureGitHubRepoExists(repoName);
  if (!repoExists) {
    await updateBuildStatus(buildId, 'FAILED');
    return;
  }

  // Récupère les fichiers du projet
  const { data: files } = await supabase
    .from('project_files')
    .select('*')
    .eq('project_id', project.id);

  if (!files || files.length === 0) {
    await updateBuildStatus(buildId, 'FAILED');
    return;
  }

  await updateBuildStatus(buildId, 'PREPARING');

  // Push les fichiers dans le repo temporaire
  for (const file of files as ProjectFile[]) {
    if (file.is_directory) continue;
    try {
      await retry(async () => {
        await octokit.repos.createOrUpdateFileContents({
          owner: GITHUB_OWNER,
          repo: repoName,
          path: `${project.id}/${file.file_path}`,
          message: `build ${buildId}: ${file.file_path}`,
          content: Buffer.from(file.content ?? '').toString('base64'),
          branch,
        });
      });
    } catch (err) {
      logger.warn(`Failed to push ${file.file_path}`, err);
    }
  }

  const inputs: GitHubWorkflowInputs = {
    build_id: buildId,
    project_id: project.id,
    repo_name: repoName,
    branch,
    build_type: buildType,
    callback_url: `${NEX_BACKEND_URL}/api/webhooks/github`,
  };

  try {
    await octokit.actions.createWorkflowDispatch({
      owner: GITHUB_OWNER,
      repo: repoName,
      workflow_id: WORKFLOW_FILE,
      ref: 'main',
      inputs: {
        build_id: inputs.build_id,
        project_id: inputs.project_id,
        branch: inputs.branch,
        build_type: inputs.build_type,
        callback_url: inputs.callback_url,
      },
    });

    await updateBuildStatus(buildId, 'BUILDING');
  } catch (err) {
    logger.error('Workflow dispatch failed', err);
    await updateBuildStatus(buildId, 'FAILED');
  }
}

export async function updateBuildStatus(
  buildId: string,
  status: Build['status']
): Promise<void> {
  const updates: Record<string, unknown> = { status };
  if (
    status === 'COMPLETED' ||
    status === 'FAILED' ||
    status === 'CANCELLED'
  ) {
    updates.completed_at = new Date().toISOString();
  }

  await supabase.from('builds').update(updates).eq('id', buildId);
}

export async function cancelBuild(
  buildId: string,
  userId: string
): Promise<boolean> {
  const { data: build, error } = await supabase
    .from('builds')
    .select('*, projects!inner(owner_id)')
    .eq('id', buildId)
    .single();

  if (error || !build) return false;

  const ownerId = (build as any).projects?.owner_id;
  if (ownerId !== userId) return false;

  if (!['QUEUED', 'PREPARING', 'BUILDING'].includes(build.status)) {
    return false;
  }

  await updateBuildStatus(buildId, 'CANCELLED');
  return true;
}

export async function handleGitHubCallback(
  payload: Record<string, unknown>
): Promise<void> {
  const buildId = payload.build_id as string;
  const status = payload.status as Build['status'];

  if (!buildId || !status) return;

  await updateBuildStatus(buildId, status);

  if (Array.isArray(payload.logs)) {
    for (const log of payload.logs as Array<{ level: string; message: string }>) {
      await supabase.from('build_logs').insert({
        build_id: buildId,
        log_level: log.level ?? 'INFO',
        message: log.message,
      });
    }
  }
}
