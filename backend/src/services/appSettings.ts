import { z } from 'zod';
import { query } from '../db/pool';

/** Pengaturan yang boleh diubah dari panel admin, beserta batas wajarnya. */
export const settingsSchema = z
  .object({
    hemat_threshold_idr: z.number().int().min(1000).max(100000),
    review_sla_hours: z.number().int().min(1).max(168),
    stale_price_days: z.number().int().min(1).max(365),
  })
  .partial()
  .strict();

export type AppSettings = Required<z.infer<typeof settingsSchema>>;

const DEFAULTS: AppSettings = { hemat_threshold_idr: 10000, review_sla_hours: 24, stale_price_days: 30 };

export async function getAppSettings(): Promise<AppSettings> {
  const rows = await query<{ key: string; value_json: unknown }>('SELECT key, value_json FROM app_settings');
  const stored = Object.fromEntries(rows.rows.map((r) => [r.key, Number(r.value_json)]));
  const pick = (key: keyof AppSettings) => (stored[key] > 0 ? stored[key] : DEFAULTS[key]);
  return {
    hemat_threshold_idr: pick('hemat_threshold_idr'),
    review_sla_hours: pick('review_sla_hours'),
    stale_price_days: pick('stale_price_days'),
  };
}
