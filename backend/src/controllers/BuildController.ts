// ============================================================
// NEX IDE - BuildController
// ============================================================

import { Response } from 'express';
import { supabase } from '../services/Services.js';
import { AuthenticatedRequest } from '../middlewares/Middlewares.js';
import {
  triggerBuild,
  cancelBuild,
  handleGitHubCallback,
} from '../build-orchestrator/Orchestrator.js';
import { checkRateLimit, verifyWebhookSignature } from '../security/Security.js';
import { WEBHOOK_SECRET } from '../services/Services.js';
import { logger, CONSTANTS } from '../utils/Utils.js';
import { BuildType } from '../types/Types.js';

export async function listBuilds(req: AuthenticatedRequest, res: Response) {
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
    .from('builds')
    .select('*')
    .eq('project_id', projectId)
    .order('created_at', { ascending: false });

  if (error) {
    return res.status(500).json({ error: error.message });
  }

  res.json({ builds: data ?? [] });
}

export async function getBuild(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const buildId = req.params.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data: build, error } = await supabase
    .from('builds')
    .select('*, projects!inner(owner_id)')
    .eq('id', buildId)
    .single();

  if (error || !build) {
    return res.status(404).json({ error: 'Build not found' });
  }

  if ((build as any).projects?.owner_id !== userId) {
    return res.status(403).json({ error: 'Forbidden' });
  }

  res.json({ build });
}

export async function createBuild(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  // Rate limit : max 3 builds/heure/user
  if (!checkRateLimit(`build:${userId}`, CONSTANTS.MAX_BUILDS_PER_HOUR, 60 * 60 * 1000)) {
    return res.status(429).json({ error: 'Rate limit exceeded (max 3 builds/hour)' });
  }

  const { project_id, build_type } = req.body;
  if (!project_id) {
    return res.status(400).json({ error: 'project_id required' });
  }

  const type = (build_type ?? 'DEBUG') as BuildType;

  const build = await triggerBuild(project_id, type, userId);
  if (!build) {
    return res.status(500).json({ error: 'Failed to trigger build' });
  }

  res.status(201).json({ build });
}

export async function cancelBuildHandler(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const buildId = req.params.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const cancelled = await cancelBuild(buildId, userId);
  if (!cancelled) {
    return res.status(400).json({ error: 'Cannot cancel this build' });
  }

  res.json({ success: true });
}

export async function getBuildLogs(req: AuthenticatedRequest, res: Response) {
  const userId = req.userId;
  const buildId = req.params.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data: build } = await supabase
    .from('builds')
    .select('*, projects!inner(owner_id)')
    .eq('id', buildId)
    .single();

  if (!build || (build as any).projects?.owner_id !== userId) {
    return res.status(403).json({ error: 'Forbidden' });
  }

  const { data, error } = await supabase
    .from('build_logs')
    .select('*')
    .eq('build_id', buildId)
    .order('created_at', { ascending: true });

  if (error) {
    return res.status(500).json({ error: error.message });
  }

  res.json({ logs: data ?? [] });
}

export async function githubWebhook(req: any, res: Response) {
  const signature = req.headers['x-hub-signature-256'];
  const rawBody = JSON.stringify(req.body);

  if (!verifyWebhookSignature(rawBody, signature, WEBHOOK_SECRET)) {
    logger.warn('Invalid webhook signature');
    return res.status(401).json({ error: 'Invalid signature' });
  }

  try {
    await handleGitHubCallback(req.body);
    res.json({ received: true });
  } catch (err) {
    logger.error('Webhook handling failed', err);
    res.status(500).json({ error: 'Webhook failed' });
  }
}
