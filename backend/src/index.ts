import express, { Request, Response } from 'express';

const app = express();

app.use(express.json());

app.get('/healthz', (_req: Request, res: Response) => {
  res.json({
    status: 'ok',
    service: 'nex-ide-backend',
    timestamp: new Date().toISOString(),
  });
});

const PORT = process.env.PORT || 3000;

if (process.env.VERCEL !== '1') {
  app.listen(PORT, () => {
    console.log(`Backend running on http://localhost:${PORT}`);
  });
}

export default app;
