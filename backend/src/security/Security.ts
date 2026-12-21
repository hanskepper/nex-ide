// ============================================================
// NEX IDE - Sécurité (JWT, HMAC, rate limit, sanitization)
// ============================================================

import crypto from 'crypto';
import { supabase } from '../services/Services.js';
import { logger } from '../utils/Utils.js';

export interface AuthResult {
  valid: boolean;
  userId?: string;
  email?: string;
}

export async function validateJwt(token: string): Promise<AuthResult> {
  if (!token) return { valid: false };

  try {
    const { data, error } = await supabase.auth.getUser(token);
    if (error || !data.user) {
      return { valid: false };
    }
    return {
      valid: true,
      userId: data.user.id,
      email: data.user.email ?? undefined,
    };
  } catch (err) {
    logger.error('JWT validation error', err);
    return { valid: false };
  }
}

export function verifyWebhookSignature(
  payload: string | Buffer,
  signature: string | undefined,
  secret: string
): boolean {
  if (!signature || !secret) return false;
  const expected =
    'sha256=' +
    crypto
      .createHmac('sha256', secret)
      .update(payload)
      .digest('hex');

  const a = Buffer.from(expected);
  const b = Buffer.from(signature);
  if (a.length !== b.length) return false;
  return crypto.timingSafeEqual(a, b);
}

const rateLimitStore = new Map<string, number[]>();

export function checkRateLimit(
  key: string,
  maxRequests: number,
  windowMs: number
): boolean {
  const now = Date.now();
  const timestamps = rateLimitStore.get(key) ?? [];
  const recent = timestamps.filter((t) => now - t < windowMs);

  if (recent.length >= maxRequests) {
    return false;
  }
  recent.push(now);
  rateLimitStore.set(key, recent);
  return true;
}

export function sanitizePath(path: string): string | null {
  if (!path) return null;
  if (path.includes('..')) return null;
  if (path.startsWith('/')) return null;
  if (path.includes('\\')) return null;
  return path;
}

export function checkZipBomb(
  uncompressedSize: number,
  compressedSize: number,
  maxRatio = 100
): boolean {
  if (compressedSize === 0) return false;
  const ratio = uncompressedSize / compressedSize;
  return ratio <= maxRatio;
}

export function hashString(input: string): string {
  return crypto.createHash('sha256').update(input).digest('hex');
}

export function verifyResourceOwnership(
  resourceOwnerId: string,
  userId: string
): boolean {
  return resourceOwnerId === userId;
}
