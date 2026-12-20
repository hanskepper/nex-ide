// ============================================================
// NEX IDE - BuildRoutes
// ============================================================

import { Router } from 'express';
import {
  listBuilds,
  getBuild,
  createBuild,
  cancelBuildHandler,
  getBuildLogs,
} from '../controllers/BuildController.js';
import {
  getArtifacts,
  downloadArtifact,
  deleteArtifact,
} from '../controllers/ArtifactController.js';
import { authMiddleware } from '../middlewares/Middlewares.js';

const router = Router();

router.use(authMiddleware);

// Builds
router.get('/project/:projectId', listBuilds);
router.post('/', createBuild);
router.get('/:id', getBuild);
router.post('/:id/cancel', cancelBuildHandler);
router.get('/:id/logs', getBuildLogs);

// Artifacts
router.get('/:buildId/artifacts', getArtifacts);
router.get('/artifacts/:id/download', downloadArtifact);
router.delete('/artifacts/:id', deleteArtifact);

export default router;
