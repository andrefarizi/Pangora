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
