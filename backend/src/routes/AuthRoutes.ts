// ============================================================
// NEX IDE - AuthRoutes
// ============================================================

import { Router } from 'express';
import {
  getCurrentUser,
  updateProfile,
  syncUser,
  registerDevice,
  getSettings,
  updateSettings,
} from '../controllers/AuthController.js';
import { authMiddleware } from '../middlewares/Middlewares.js';

const router = Router();

router.get('/me', authMiddleware, getCurrentUser);
router.put('/profile', authMiddleware, updateProfile);
router.post('/sync', authMiddleware, syncUser);
router.post('/devices', authMiddleware, registerDevice);
router.get('/settings', authMiddleware, getSettings);
router.put('/settings', authMiddleware, updateSettings);

export default router;
