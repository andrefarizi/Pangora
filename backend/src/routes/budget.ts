import { Router } from 'express';
import { z } from 'zod';
import { query } from '../db/pool';
import { asyncHandler, HttpError } from '../middleware/errorHandler';
import { requireAuth } from '../middleware/auth';

const router = Router();

function formatExpense(e: any) {
  return {
    id: e.id,
    title: e.item_title,
    amount: Number(e.amount_idr),
    mealSlot: e.meal_slot,
    mode: e.source_type,
    spentDate: e.spent_date,
    dateLabel: String(e.spent_date),
    timeLabel: new Date(e.created_at).toLocaleTimeString('id-ID', { hour: '2-digit', minute: '2-digit' }),
    calories: Number(e.calories || 400),
    proteinG: Number(e.protein_g || 18),
    carbsG: Number(e.carbs_g || 48),
    fatG: Number(e.fat_g || 12),
    note: e.note || '',
    drawableKey: e.drawable_key || 'img_menu_nasi_ayam_bakar_kangkung',
  };
}

router.get(
  '/budget/summary',
  requireAuth,
  asyncHandler(async (req, res) => {
    const uid = req.user!.sub;
    const cfgRes = await query('SELECT * FROM budget_configs WHERE user_id = $1', [uid]);
    const cfg = cfgRes.rows[0] || {
      is_monthly: false,
      daily_budget_idr: 25000,
      monthly_budget_idr: 750000,
      breakfast_percent: 30,
      lunch_percent: 40,
      dinner_percent: 30,
      end_of_month_mode: true,
    };

    const dailyBudget = Number(cfg.daily_budget_idr);
    const todayRes = await query(
      `SELECT COALESCE(SUM(amount_idr),0)::int AS spent,
              COALESCE(SUM(calories),0)::int AS calories,
              COALESCE(SUM(protein_g),0)::int AS protein_g,
              COALESCE(SUM(carbs_g),0)::int AS carbs_g,
              COALESCE(SUM(fat_g),0)::int AS fat_g
       FROM expense_logs WHERE user_id = $1 AND spent_date = CURRENT_DATE`,
      [uid]
    );
    const spentToday = Number(todayRes.rows[0].spent);
    const ratio = dailyBudget > 0 ? spentToday / dailyBudget : 0;

    const weekRes = await query(
      `SELECT spent_date::text AS date, SUM(amount_idr)::int AS total
       FROM expense_logs
       WHERE user_id = $1 AND spent_date >= CURRENT_DATE - INTERVAL '6 days'
       GROUP BY spent_date
       ORDER BY spent_date ASC`,
      [uid]
    );

    const monthRes = await query(
      `SELECT COALESCE(SUM(amount_idr),0)::int AS total, COUNT(*)::int AS count
       FROM expense_logs
       WHERE user_id = $1 AND DATE_TRUNC('month', spent_date) = DATE_TRUNC('month', CURRENT_DATE)`,
      [uid]
    );

    const todayListRes = await query(
      'SELECT * FROM expense_logs WHERE user_id = $1 AND spent_date = CURRENT_DATE ORDER BY created_at DESC',
      [uid]
    );

    res.json({
      config: {
        isMonthly: Boolean(cfg.is_monthly),
        dailyBudget,
        monthlyBudget: Number(cfg.monthly_budget_idr),
        breakfastPercent: Number(cfg.breakfast_percent),
        lunchPercent: Number(cfg.lunch_percent),
        dinnerPercent: Number(cfg.dinner_percent),
        endOfMonthMode: Boolean(cfg.end_of_month_mode),
      },
      spentToday,
      remainingToday: Math.max(0, dailyBudget - spentToday),
      usagePercent: Math.round(ratio * 100),
      warningLevel: ratio >= 1 ? 'EXCEEDED' : ratio >= 0.85 ? 'WARNING' : 'SAFE',
      macrosToday: {
        calories: Number(todayRes.rows[0].calories),
        proteinG: Number(todayRes.rows[0].protein_g),
        carbsG: Number(todayRes.rows[0].carbs_g),
        fatG: Number(todayRes.rows[0].fat_g),
      },
      weeklyTotals: weekRes.rows,
      monthlyTotal: Number(monthRes.rows[0].total),
      monthlyCount: Number(monthRes.rows[0].count),
      todayExpenses: todayListRes.rows.map(formatExpense),
    });
  })
);

router.put(
  '/budget/config',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        isMonthly: z.boolean().default(false),
        dailyBudget: z.number().int().min(5000).max(1_000_000),
        monthlyBudget: z.number().int().min(50000).max(30_000_000),
        breakfastPercent: z.number().int().min(0).max(100).default(30),
        lunchPercent: z.number().int().min(0).max(100).default(40),
        dinnerPercent: z.number().int().min(0).max(100).default(30),
        endOfMonthMode: z.boolean().default(true),
      })
      .parse(req.body);

    const uid = req.user!.sub;
    await query(
      `INSERT INTO budget_configs (user_id, is_monthly, daily_budget_idr, monthly_budget_idr, breakfast_percent, lunch_percent, dinner_percent, end_of_month_mode)
       VALUES ($1,$2,$3,$4,$5,$6,$7,$8)
       ON CONFLICT (user_id) DO UPDATE SET
         is_monthly=EXCLUDED.is_monthly,
         daily_budget_idr=EXCLUDED.daily_budget_idr,
         monthly_budget_idr=EXCLUDED.monthly_budget_idr,
         breakfast_percent=EXCLUDED.breakfast_percent,
         lunch_percent=EXCLUDED.lunch_percent,
         dinner_percent=EXCLUDED.dinner_percent,
         end_of_month_mode=EXCLUDED.end_of_month_mode,
         updated_at=NOW()`,
      [uid, body.isMonthly, body.dailyBudget, body.monthlyBudget, body.breakfastPercent, body.lunchPercent, body.dinnerPercent, body.endOfMonthMode]
    );
    res.json({ message: 'Pengaturan budget diperbarui.', config: body });
  })
);

router.get(
  '/expenses',
  requireAuth,
  asyncHandler(async (req, res) => {
    const sourceType = req.query.sourceType ? String(req.query.sourceType).toUpperCase() : null;
    const params: unknown[] = [req.user!.sub];
    let filter = '';
    if (sourceType && ['BELI_JADI', 'MASAK_SENDIRI'].includes(sourceType)) {
      params.push(sourceType);
      filter = `AND source_type = $${params.length}`;
    }
    const result = await query(
      `SELECT * FROM expense_logs WHERE user_id = $1 ${filter} ORDER BY spent_date DESC, created_at DESC LIMIT 100`,
      params
    );
    res.json({ expenses: result.rows.map(formatExpense) });
  })
);

router.get(
  '/expenses/:id',
  requireAuth,
  asyncHandler(async (req, res) => {
    const result = await query(
      'SELECT * FROM expense_logs WHERE id = $1 AND user_id = $2',
      [req.params.id, req.user!.sub]
    );
    if (result.rowCount === 0) throw new HttpError(404, 'Catatan pengeluaran tidak ditemukan.');
    res.json({ expense: formatExpense(result.rows[0]) });
  })
);

router.post(
  '/expenses',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        title: z.string().min(1).max(160),
        amount: z.number().int().min(0),
        mealSlot: z.enum(['SARAPAN', 'SIANG', 'MALAM', 'CAMILAN']).default('SIANG'),
        mode: z.enum(['BELI_JADI', 'MASAK_SENDIRI']).default('BELI_JADI'),
        note: z.string().max(400).default(''),
        calories: z.number().int().default(420),
        proteinG: z.number().int().default(20),
        carbsG: z.number().int().default(48),
        fatG: z.number().int().default(12),
        drawableKey: z.string().optional(),
      })
      .parse(req.body);

    const drw =
      body.drawableKey ||
      (body.mode === 'MASAK_SENDIRI'
        ? 'img_menu_tumis_bayam_tempe_telur'
        : 'img_menu_nasi_ayam_bakar_kangkung');

    const inserted = await query(
      `INSERT INTO expense_logs (user_id, spent_date, meal_slot, source_type, item_title, amount_idr, calories, protein_g, carbs_g, fat_g, note, drawable_key)
       VALUES ($1, CURRENT_DATE, $2, $3, $4, $5, $6, $7, $8, $9, $10, $11)
       RETURNING *`,
      [req.user!.sub, body.mealSlot, body.mode, body.title, body.amount, body.calories, body.proteinG, body.carbsG, body.fatG, body.note, drw]
    );

    res.status(201).json({ expense: formatExpense(inserted.rows[0]) });
  })
);

router.patch(
  '/expenses/:id',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        title: z.string().min(1).max(160).optional(),
        amount: z.number().int().min(0).optional(),
        mealSlot: z.enum(['SARAPAN', 'SIANG', 'MALAM', 'CAMILAN']).optional(),
        mode: z.enum(['BELI_JADI', 'MASAK_SENDIRI']).optional(),
        note: z.string().max(400).optional(),
      })
      .parse(req.body);

    const updated = await query(
      `UPDATE expense_logs SET
         item_title = COALESCE($1, item_title),
         amount_idr = COALESCE($2, amount_idr),
         meal_slot = COALESCE($3, meal_slot),
         source_type = COALESCE($4, source_type),
         note = COALESCE($5, note)
       WHERE id = $6 AND user_id = $7
       RETURNING *`,
      [body.title ?? null, body.amount ?? null, body.mealSlot ?? null, body.mode ?? null, body.note ?? null, req.params.id, req.user!.sub]
    );
    if (updated.rowCount === 0) throw new HttpError(404, 'Catatan pengeluaran tidak ditemukan.');
    res.json({ expense: formatExpense(updated.rows[0]) });
  })
);

router.delete(
  '/expenses/:id',
  requireAuth,
  asyncHandler(async (req, res) => {
    const deleted = await query(
      'DELETE FROM expense_logs WHERE id = $1 AND user_id = $2 RETURNING id',
      [req.params.id, req.user!.sub]
    );
    if (deleted.rowCount === 0) throw new HttpError(404, 'Catatan pengeluaran tidak ditemukan.');
    res.json({ message: 'Catatan pengeluaran dihapus.' });
  })
);

export default router;
