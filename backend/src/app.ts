import express from 'express';
import cors from 'cors';
import helmet from 'helmet';
import morgan from 'morgan';
import { corsOrigins, env } from './config/env';
import { errorHandler } from './middleware/errorHandler';
import { uploadDir } from './utils/upload';
import { query } from './db/pool';

import authRoutes from './routes/auth';
import profileRoutes from './routes/profile';
import homeAndMenusRoutes from './routes/homeAndMenus';
import warungsRoutes from './routes/warungs';
import budgetRoutes from './routes/budget';
import scanRoutes from './routes/scan';
import creatorAndRecipesRoutes from './routes/creatorAndRecipes';
import communityRoutes from './routes/community';
import mealPlansRoutes from './routes/mealPlans';
import engagementRoutes from './routes/engagement';
import adminRoutes from './routes/admin';

export const app = express();

app.use(helmet({ crossOriginResourcePolicy: { policy: 'cross-origin' } }));
app.use(
  cors({
    origin: (origin, cb) => {
      if (!origin || corsOrigins.includes(origin) || env.NODE_ENV === 'development') {
        cb(null, true);
      } else {
        cb(new Error('Origin tidak diizinkan CORS'));
      }
    },
    credentials: true,
  })
);
if (env.NODE_ENV !== 'test') {
  app.use(morgan('dev'));
}
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true }));
app.use('/uploads', express.static(uploadDir));

app.get('/api/v1/health', async (_req, res) => {
  try {
    await query('SELECT 1');
    res.json({
      status: 'ok',
      service: 'pangora-backend',
      db: 'connected',
      geminiConfigured: Boolean(env.GEMINI_API_KEY),
      geminiModel: env.GEMINI_MODEL,
      timestamp: new Date().toISOString(),
    });
  } catch (err) {
    res.status(503).json({ status: 'error', db: 'disconnected', error: (err as Error).message });
  }
});

app.use('/api/v1/auth', authRoutes);
app.use('/api/v1', profileRoutes);
app.use('/api/v1', homeAndMenusRoutes);
app.use('/api/v1/warungs', warungsRoutes);
app.use('/api/v1', budgetRoutes);
app.use('/api/v1', scanRoutes);
app.use('/api/v1', creatorAndRecipesRoutes);
app.use('/api/v1', communityRoutes);
app.use('/api/v1', mealPlansRoutes);
app.use('/api/v1', engagementRoutes);
app.use('/api/v1/admin', adminRoutes);

app.use((_req, res) => {
  res.status(404).json({ error: 'Endpoint tidak ditemukan.' });
});

app.use(errorHandler);
