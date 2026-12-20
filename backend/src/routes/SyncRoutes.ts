// ============================================================
// NEX IDE - SyncRoutes
// ============================================================

import { Router } from 'express';
import {
  pushSyncOperations,
  pullSyncOperations,
  listConflicts,
  resolveConflict,
} from '../controllers/SyncController.js';
import { authMiddleware } from '../middlewares/Middlewares.js';

const router = Router();

router.use(authMiddleware);

router.post('/:projectId/push', pushSyncOperations);
router.get('/:projectId/pull', pullSyncOperations);
router.get('/:projectId/conflicts', listConflicts);
router.post('/conflicts/:id/resolve', resolveConflict);

export default router;
