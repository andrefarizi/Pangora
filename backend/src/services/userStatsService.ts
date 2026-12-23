import { query } from '../db/pool';
import { addDays, startOfDay, toIsoDate } from '../utils/dates';

/**
 * Statistik profil yang dihitung dari catatan pengeluaran sebenarnya.
 * - streakDays: hari berturut-turut yang tercatat dan tidak melewati budget harian,
 *   berakhir hari ini atau kemarin (hari ini belum tentu sudah dicatat).
 * - monthlySaved: selisih budget dengan pengeluaran pada hari-hari yang tercatat bulan ini.
 */
export async function getUserStats(userId: string): Promise<{ streakDays: number; monthlySaved: number }> {
  const cfg = await query<any>('SELECT daily_budget_idr FROM budget_configs WHERE user_id = $1', [userId]);
  const dailyBudget = Number(cfg.rows[0]?.daily_budget_idr ?? 25000);

  const res = await query<any>(
    `SELECT spent_date::text AS date, SUM(amount_idr)::int AS total
     FROM expense_logs WHERE user_id = $1 GROUP BY spent_date`,
    [userId]
  );
  const totals = new Map<string, number>(res.rows.map((r) => [r.date, Number(r.total)]));

  const today = startOfDay(new Date());
  const kept = (d: Date) => {
    const total = totals.get(toIsoDate(d));
    return total !== undefined && total <= dailyBudget;
  };
  let cursor = totals.has(toIsoDate(today)) ? today : addDays(today, -1);
  let streakDays = 0;
  while (kept(cursor)) {
    streakDays += 1;
    cursor = addDays(cursor, -1);
  }

  const monthPrefix = toIsoDate(today).slice(0, 7);
  let balance = 0;
  for (const [date, total] of totals) {
    if (date.startsWith(monthPrefix)) balance += dailyBudget - total;
  }
  return { streakDays, monthlySaved: Math.max(0, balance) };
}

/** Kata pada nama menu yang menandakan menu bersayur. */
const VEGETABLE_PATTERN = '(sayur|bayam|kangkung|sawi|sop|pecel|gado|lalapan|capcay|urap|tumis)';

/**
 * Menghitung progres tiap lencana dari catatan pengguna, lalu membuka lencana yang targetnya tercapai.
 * Lencana yang sudah terbuka tidak pernah dikunci lagi.
 */
export async function syncBadges(userId: string, stats: { streakDays: number; monthlySaved: number }): Promise<void> {
  const res = await query<any>(
    `SELECT COUNT(DISTINCT spent_date) FILTER (WHERE meal_slot = 'SARAPAN')::int AS breakfast_days,
            COUNT(DISTINCT item_title) FILTER (WHERE source_type = 'MASAK_SENDIRI')::int AS cooked,
            COUNT(*) FILTER (WHERE spent_date > CURRENT_DATE - 7 AND item_title ~* $2)::int AS vegetable_meals
     FROM expense_logs WHERE user_id = $1 AND spent_date <= CURRENT_DATE`,
    [userId, VEGETABLE_PATTERN]
  );
  const row = res.rows[0];
  const progress: Record<string, number> = {
    MASTER_HEMAT: stats.streakDays,
    STREAK_30: stats.streakDays,
    JUARA_BUDGET: stats.monthlySaved,
    SARAPAN_RAJIN: Number(row?.breakfast_days || 0),
    KOKI_KOS: Number(row?.cooked || 0),
    PEJUANG_SAYUR: Number(row?.vegetable_meals || 0),
  };
  await query(
    `INSERT INTO user_badges (user_id, badge_id, progress_value, unlocked, unlocked_at)
     SELECT $1, b.id, LEAST(p.value, b.target_value), p.value >= b.target_value,
            CASE WHEN p.value >= b.target_value THEN NOW() END
     FROM badges b JOIN unnest($2::text[], $3::int[]) AS p(code, value) ON p.code = b.code
     ON CONFLICT (user_id, badge_id) DO UPDATE
       SET progress_value = EXCLUDED.progress_value,
           unlocked = user_badges.unlocked OR EXCLUDED.unlocked,
           unlocked_at = COALESCE(user_badges.unlocked_at, EXCLUDED.unlocked_at)`,
    [userId, Object.keys(progress), Object.values(progress).map((v) => Math.round(v))]
  );
}
