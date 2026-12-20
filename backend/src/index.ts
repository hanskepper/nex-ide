// ============================================================
// NEX IDE - Index (point d'entrée Vercel)
// ============================================================

import app from './app.js';
import { logger } from './utils/Utils.js';

const PORT = process.env.PORT || 3000;

if (process.env.VERCEL !== '1') {
  app.listen(PORT, () => {
    logger.info(`NEX IDE backend running on http://localhost:${PORT}`);
  });
}

export default app;
