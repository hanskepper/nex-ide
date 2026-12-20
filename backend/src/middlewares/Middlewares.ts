// ============================================================
// NEX IDE - Middlewares
// ============================================================

import { Request, Response, NextFunction } from 'express';
import { validateJwt, checkRateLimit } from '../security/Security.js';
import { logger } from '../utils/Utils.js';

export interface AuthenticatedRequest extends Request {
  userId?: string;
  userEmail?: string;
}

export async function authMiddleware(
  req: AuthenticatedRequest,
  res: Response,
  next: NextFunction
) {
  const authHeader = req.headers.authorization;
  if (!authHeader?.startsWith('Bearer ')) {
    return res.status(401).json({ error: 'Missing bearer token' });
  }

  const token = authHeader.slice(7);
  const result = await validateJwt(token);

  if (!result.valid || !result.userId) {
    return res.status(401).json({ error: 'Invalid token' });
  }

  req.userId = result.userId;
  req.userEmail = result.email;
  next();
}

export function rateLimiter(maxRequests: number, windowMs: number) {
  return (req: Request, res: Response, next: NextFunction) => {
    const key =
      (req as AuthenticatedRequest).userId ??
      req.ip ??
      'anonymous';

    if (!checkRateLimit(`${key}:${req.path}`, maxRequests, windowMs)) {
      return res.status(429).json({ error: 'Rate limit exceeded' });
    }
    next();
  };
}

export function corsMiddleware(
  _req: Request,
  res: Response,
  next: NextFunction
) {
  res.header('Access-Control-Allow-Origin', '*');
  res.header(
    'Access-Control-Allow-Headers',
    'Origin, X-Requested-With, Content-Type, Accept, Authorization'
  );
  res.header('Access-Control-Allow-Methods', 'GET, POST, PUT, PATCH, DELETE, OPTIONS');
  if (_req.method === 'OPTIONS') {
    return res.sendStatus(200);
  }
  next();
}

export function errorHandler(
  err: Error,
  _req: Request,
  res: Response,
  _next: NextFunction
) {
  logger.error('Unhandled error', err);
  res.status(500).json({ error: 'Internal server error' });
}

export function notFoundHandler(_req: Request, res: Response) {
  res.status(404).json({ error: 'Not found' });
}

export function validateBody<T>(
  req: Request,
  res: Response,
  requiredFields: string[]
): T | null {
  const body = req.body as Record<string, unknown>;
  const missing = requiredFields.filter(
    (field) => body[field] === undefined || body[field] === null
  );

  if (missing.length > 0) {
    res.status(400).json({
      error: `Missing required fields: ${missing.join(', ')}`,
    });
    return null;
  }

  return body as T;
}
