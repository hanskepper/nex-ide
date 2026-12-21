// ============================================================
// NEX IDE - MiscRoutes (Notifications + Git + Templates)
// ============================================================

import { Router, Response } from 'express';
import {
  listNotifications,
  markAsRead,
  markAllAsRead,
  deleteNotification,
} from '../controllers/NotificationController.js';
import {
  listConnections,
  createConnection,
  deleteConnection,
  importFromGitHub,
} from '../controllers/GitController.js';
import { authMiddleware, AuthenticatedRequest } from '../middlewares/Middlewares.js';
import { supabase } from '../services/Services.js';

const router = Router();

router.use(authMiddleware);

// Notifications
router.get('/notifications', listNotifications);
router.put('/notifications/:id/read', markAsRead);
router.post('/notifications/read-all', markAllAsRead);
router.delete('/notifications/:id', deleteNotification);

// Git connections
router.get('/git/connections', listConnections);
router.post('/git/connections', createConnection);
router.delete('/git/connections/:id', deleteConnection);
router.post('/git/import', importFromGitHub);

// Templates (public en lecture)
router.get('/templates', async (_req: AuthenticatedRequest, res: Response) => {
  const { data, error } = await supabase
    .from('project_templates')
    .select('*')
    .order('name', { ascending: true });

  if (error) return res.status(500).json({ error: error.message });
  res.json({ templates: data ?? [] });
});

export default router;
