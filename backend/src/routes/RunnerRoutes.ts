// ============================================================
// NEX IDE - RunnerRoutes
// ============================================================

import { Router, Response } from 'express';
import { supabase } from '../services/Services.js';
import { authMiddleware, AuthenticatedRequest } from '../middlewares/Middlewares.js';
import { logger } from '../utils/Utils.js';

const router = Router();

router.use(authMiddleware);

router.get('/', async (req: AuthenticatedRequest, res: Response) => {
  const userId = req.userId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data, error } = await supabase
    .from('runners')
    .select('*')
    .eq('owner_id', userId);

  if (error) return res.status(500).json({ error: error.message });
  res.json({ runners: data ?? [] });
});

router.post('/', async (req: AuthenticatedRequest, res: Response) => {
  const userId = req.userId;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { name, capabilities } = req.body;
  if (!name) return res.status(400).json({ error: 'name required' });

  const { data, error } = await supabase
    .from('runners')
    .insert({
      name,
      owner_id: userId,
      status: 'OFFLINE',
      capabilities: capabilities ?? null,
    })
    .select()
    .single();

  if (error) {
    logger.error('Create runner failed', error);
    return res.status(500).json({ error: error.message });
  }
  res.status(201).json({ runner: data });
});

router.post('/:id/heartbeat', async (req: AuthenticatedRequest, res: Response) => {
  const userId = req.userId;
  const runnerId = req.params.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { error } = await supabase
    .from('runners')
    .update({
      last_heartbeat: new Date().toISOString(),
      status: 'ONLINE',
    })
    .eq('id', runnerId)
    .eq('owner_id', userId);

  if (error) return res.status(500).json({ error: error.message });
  res.json({ success: true });
});

router.get('/:id/tasks', async (req: AuthenticatedRequest, res: Response) => {
  const userId = req.userId;
  const runnerId = req.params.id;
  if (!userId) return res.status(401).json({ error: 'Unauthorized' });

  const { data, error } = await supabase
    .from('runner_tasks')
    .select('*')
    .eq('runner_id', runnerId);

  if (error) return res.status(500).json({ error: error.message });
  res.json({ tasks: data ?? [] });
});

export default router;
