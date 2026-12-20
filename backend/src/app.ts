// ============================================================
// NEX IDE - App (bootstrap Express)
// ============================================================

import express, { Request, Response } from 'express';
import authRoutes from './routes/AuthRoutes.js';
import projectRoutes from './routes/ProjectRoutes.js';
import buildRoutes from './routes/BuildRoutes.js';
import syncRoutes from './routes/SyncRoutes.js';
import runnerRoutes from './routes/RunnerRoutes.js';
import miscRoutes from './routes/MiscRoutes.js';
import {
  corsMiddleware,
  errorHandler,
  notFoundHandler,
} from './middlewares/Middlewares.js';
import { githubWebhook } from './controllers/BuildController.js';

const app = express();

// CORS
app.use(corsMiddleware);

// Body parser (RAW pour webhook)
app.use(
  express.json({
    limit: '10mb',
    verify: (req, _res, buf) => {
      if (req.url?.includes('/api/webhooks/github')) {
        (req as any).rawBody = buf;
      }
    },
  })
);

// Health check
app.get('/healthz', (_req: Request, res: Response) => {
  res.json({
    status: 'ok',
    service: 'nex-ide-backend',
    timestamp: new Date().toISOString(),
  });
});

// Webhook GitHub (pas d'auth JWT — vérification HMAC)
app.post('/api/webhooks/github', githubWebhook);

// Routes API
app.use('/api/auth', authRoutes);
app.use('/api/projects', projectRoutes);
app.use('/api/builds', buildRoutes);
app.use('/api/sync', syncRoutes);
app.use('/api/runners', runnerRoutes);
app.use('/api', miscRoutes);

// 404 + Error handler
app.use(notFoundHandler);
app.use(errorHandler);

export default app;
