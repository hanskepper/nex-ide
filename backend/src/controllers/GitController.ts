// ============================================================
// NEX IDE - GitController
// ============================================================

import { Response } from 'express';
import { supabase } from '../services/Services.js';
import { AuthenticatedRequest } from '../middlewares/Middlewares.js';
import { logger } from '../utils/Utils.js';

export async function listConnections(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data, error } = await supabase
    .from('git_connections')
    .select('id, provider, created_at, updated_at') // ne retourne pas le token
    .eq('user_id', userId);

  if (error) return res.status(500).json({ error: error.message });

  res.json({ connections: data ?? [] });
}

export async function createConnection(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { provider, access_token } = req.body;
  if (!provider || !access_token) {
    return res.status(400).json({ error: 'provider and access_token required' });
  }

  if (!['GITHUB', 'GITLAB', 'BITBUCKET'].includes(provider)) {
    return res.status(400).json({ error: 'Invalid provider' });
  }

  const { data, error } = await supabase
    .from('git_connections')
    .upsert(
      {
        user_id: userId,
        provider,
        access_token,
      },
      { onConflict: 'user_id,provider' }
    )
    .select('id, provider, created_at, updated_at')
    .single();

  if (error) {
    logger.error('createConnection failed', error);
    return res.status(500).json({ error: error.message });
  }

  res.status(201).json({ connection: data });
}

export async function deleteConnection(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const connectionId = req.params.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { error } = await supabase
    .from('git_connections')
    .delete()
    .eq('id', connectionId)
    .eq('user_id', userId);

  if (error) return res.status(500).json({ error: error.message });

  res.json({ success: true });
}

export async function importFromGitHub(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { repo_url, branch, name } = req.body;
  if (!repo_url) {
    return res.status(400).json({ error: 'repo_url required' });
  }

  // Récupère le token GitHub de l'utilisateur
  const { data: conn } = await supabase
    .from('git_connections')
    .select('access_token')
    .eq('user_id', userId)
    .eq('provider', 'GITHUB')
    .single();

  if (!conn) {
    return res.status(400).json({ error: 'No GitHub connection found' });
  }

  try {
    // Parse l'URL GitHub : https://github.com/owner/repo
    const match = repo_url.match(/github\.com\/([^\/]+)\/([^\/\.]+)/);
    if (!match) {
      return res.status(400).json({ error: 'Invalid GitHub URL' });
    }

    const [, owner, repo] = match;
    const { Octokit } = await import('@octokit/rest');
    const octokit = new Octokit({ auth: conn.access_token });

    // Crée le projet
    const { data: project, error: pErr } = await supabase
      .from('projects')
      .insert({
        owner_id: userId,
        name: name ?? repo,
        package_name: `com.nexide.${repo.toLowerCase().replace(/[^a-z0-9]/g, '')}`,
        project_type: 'COMPOSE_APP',
      })
      .select()
      .single();

    if (pErr || !project) {
      return res.status(500).json({ error: pErr?.message ?? 'Failed to create project' });
    }

    // Récupère l'arbre des fichiers
    const ref = branch ?? 'main';
    const { data: tree } = await octokit.git.getTree({
      owner,
      repo,
      tree_sha: ref,
      recursive: 'true',
    });

    let imported = 0;
    for (const item of tree.tree) {
      if (item.type !== 'blob' || !item.path) continue;

      try {
        const { data: blob } = await octokit.git.getBlob({
          owner,
          repo,
          file_sha: item.sha!,
        });

        const content = Buffer.from(blob.content, blob.encoding as BufferEncoding).toString('utf-8');

        await supabase.from('project_files').insert({
          project_id: project.id,
          file_path: item.path,
          content,
          is_directory: false,
        });
        imported++;
      } catch (err) {
        logger.warn(`Import file failed: ${item.path}`, err);
      }
    }

    res.status(201).json({
      project,
      imported_files: imported,
    });
  } catch (err) {
    logger.error('GitHub import failed', err);
    res.status(500).json({ error: 'Import failed' });
  }
}
