// ============================================================
// NEX IDE - Utilitaires
// ============================================================

export const logger = {
  info: (msg: string, ...args: unknown[]) => {
    console.log(`[INFO] ${new Date().toISOString()} — ${msg}`, ...args);
  },
  warn: (msg: string, ...args: unknown[]) => {
    console.warn(`[WARN] ${new Date().toISOString()} — ${msg}`, ...args);
  },
  error: (msg: string, ...args: unknown[]) => {
    console.error(`[ERROR] ${new Date().toISOString()} — ${msg}`, ...args);
  },
  debug: (msg: string, ...args: unknown[]) => {
    if (process.env.LOG_LEVEL === 'debug') {
      console.debug(`[DEBUG] ${new Date().toISOString()} — ${msg}`, ...args);
    }
  },
};

export async function retry<T>(
  fn: () => Promise<T>,
  attempts = 3,
  delayMs = 500
): Promise<T> {
  let lastError: unknown;
  for (let i = 0; i < attempts; i++) {
    try {
      return await fn();
    } catch (err) {
      lastError = err;
      logger.warn(`Retry ${i + 1}/${attempts} failed`, err);
      if (i < attempts - 1) {
        await new Promise((r) => setTimeout(r, delayMs * (i + 1)));
      }
    }
  }
  throw lastError;
}

export function generateId(): string {
  return crypto.randomUUID();
}

export function isValidPackageName(name: string): boolean {
  return /^[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+$/.test(name);
}

export function sanitizeFileName(name: string): string {
  return name.replace(/[^a-zA-Z0-9._-]/g, '_');
}

export function sleep(ms: number): Promise<void> {
  return new Promise((resolve) => setTimeout(resolve, ms));
}

export function toJsonResponse<T>(data: T): { success: true; data: T } {
  return { success: true, data };
}

export function toErrorResponse(message: string): { success: false; error: string } {
  return { success: false, error: message };
}

export const CONSTANTS = {
  MAX_PROJECT_NAME_LENGTH: 100,
  MAX_DESCRIPTION_LENGTH: 500,
  MAX_FILE_SIZE_BYTES: 50 * 1024 * 1024,
  MAX_ARTIFACT_SIZE_BYTES: 200 * 1024 * 1024,
  MAX_PROJECT_SIZE_BYTES: 50 * 1024 * 1024,
  BUILD_TIMEOUT_MS: 15 * 60 * 1000,
  MAX_BUILDS_PER_HOUR: 3,
  MAX_SIGNED_URL_EXPIRY_SEC: 300,
} as const;

export function isNonEmptyString(value: unknown): value is string {
  return typeof value === 'string' && value.trim().length > 0;
}

export function truncate(str: string, maxLength: number): string {
  if (str.length <= maxLength) return str;
  return str.slice(0, maxLength - 3) + '...';
}
