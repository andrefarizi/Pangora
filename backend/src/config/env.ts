import dotenv from 'dotenv';
import { z } from 'zod';

dotenv.config();

const envSchema = z.object({
  NODE_ENV: z.enum(['development', 'test', 'production']).default('development'),
  PORT: z.coerce.number().int().positive().default(3000),
  HOST: z.string().default('0.0.0.0'),
  DATABASE_URL: z.string().min(1).default('postgresql://postgres@127.0.0.1:5432/pangora'),
  JWT_SECRET: z.string().min(16).default('pangora_dev_jwt_secret_key_2026_very_long_string'),
  JWT_REFRESH_SECRET: z.string().min(16).default('pangora_dev_refresh_secret_key_2026_very_long_string'),
  OTP_LENGTH: z.coerce.number().int().min(4).max(6).default(4),
  OTP_EXPIRES_MINUTES: z.coerce.number().int().min(1).max(30).default(5),
  GEMINI_API_KEY: z.string().optional().default(''),
  GEMINI_MODEL: z.string().default('gemini-3.5-flash-lite'),
  OSRM_BASE_URL: z.string().default('https://router.project-osrm.org'),
  CORS_ORIGINS: z.string().default('http://localhost:3001,http://127.0.0.1:3001'),
  UPLOAD_DIR: z.string().default('uploads'),
});

export const env = envSchema.parse(process.env);
export const corsOrigins = env.CORS_ORIGINS.split(',')
  .map((s) => s.trim())
  .filter(Boolean);
