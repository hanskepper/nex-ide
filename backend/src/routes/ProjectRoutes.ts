// ============================================================
// NEX IDE - ProjectRoutes
// ============================================================

import { Router } from 'express';
import {
  listProjects,
  getProject,
  createProject,
  updateProject,
  deleteProject,
} from '../controllers/ProjectController.js';
import {
  listFiles,
  getFile,
  createFile,
  updateFile,
  deleteFile,
} from '../controllers/FileController.js';
import { authMiddleware } from '../middlewares/Middlewares.js';

const router = Router();

router.use(authMiddleware);

// Projects
router.get('/', listProjects);
router.post('/', createProject);
router.get('/:id', getProject);
router.put('/:id', updateProject);
router.delete('/:id', deleteProject);

// Files (nested under project)
router.get('/:projectId/files', listFiles);
router.post('/:projectId/files', createFile);
router.get('/:projectId/files/:fileId', getFile);
router.put('/:projectId/files/:fileId', updateFile);
router.delete('/:projectId/files/:fileId', deleteFile);

export default router;
