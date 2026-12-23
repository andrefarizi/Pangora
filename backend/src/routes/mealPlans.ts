import { Router } from 'express';
import { z } from 'zod';
import { query } from '../db/pool';
import { asyncHandler, HttpError } from '../middleware/errorHandler';
import { requireAuth } from '../middleware/auth';
import { assignMealSlot, generateMealPlan, getActiveMealPlan, previewMealPlan } from '../services/mealPlanService';

const router = Router();

router.get(
  '/meal-plans/active',
  requireAuth,
  asyncHandler(async (req, res) => {
    const plan = await getActiveMealPlan(req.user!.sub);
    res.json({ mealPlan: plan });
  })
);

router.post(
  '/meal-plans/generate',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        daysCount: z.number().int().min(3).max(14).default(7),
        dailyBudgetIdr: z.number().int().min(5000).optional(),
        usePantry: z.boolean().default(true),
        pantryItems: z.array(z.string()).default([]),
        avoidRepeats: z.boolean().default(true),
        preview: z.boolean().default(false),
      })
      .parse(req.body);

    let budget = body.dailyBudgetIdr;
    if (!budget) {
      const bRes = await query('SELECT daily_budget_idr FROM budget_configs WHERE user_id = $1', [req.user!.sub]);
      budget = Number(bRes.rows[0]?.daily_budget_idr ?? 25000);
    }

    const params = {
      userId: req.user!.sub,
      daysCount: body.daysCount,
      dailyBudgetIdr: budget,
      usePantry: body.usePantry,
      pantryItems: body.pantryItems,
      avoidRepeats: body.avoidRepeats,
    };

    if (body.preview) {
      res.json({ mealPlan: await previewMealPlan(params) });
      return;
    }
    res.status(201).json({ mealPlan: await generateMealPlan(params) });
  })
);

router.post(
  '/meal-plans/slots',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        date: z.string(),
        mealSlot: z.enum(['SARAPAN', 'SIANG', 'MALAM']),
        menuId: z.string().min(1),
      })
      .parse(req.body);
    res.json({ mealPlan: await assignMealSlot({ userId: req.user!.sub, ...body }) });
  })
);

router.patch(
  '/meal-plans/:id/slots/:slotId',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        menuId: z.string().uuid().optional(),
        title: z.string().optional(),
        priceIdr: z.number().int().min(0).optional(),
        calories: z.number().int().optional(),
        isDone: z.boolean().optional(),
        drawableKey: z.string().optional(),
      })
      .parse(req.body);

    const updated = await query(
      `UPDATE meal_plan_slots s SET
         menu_id = COALESCE($1, s.menu_id),
         title = COALESCE($2, s.title),
         price_idr = COALESCE($3, s.price_idr),
         calories = COALESCE($4, s.calories),
         is_done = COALESCE($5, s.is_done),
         drawable_key = COALESCE($6, s.drawable_key)
       FROM meal_plans p
       WHERE s.meal_plan_id = p.id AND p.id = $7 AND s.id = $8 AND p.user_id = $9
       RETURNING s.*`,
      [
        body.menuId ?? null,
        body.title ?? null,
        body.priceIdr ?? null,
        body.calories ?? null,
        body.isDone ?? null,
        body.drawableKey ?? null,
        req.params.id,
        req.params.slotId,
        req.user!.sub,
      ]
    );
    if (updated.rowCount === 0) throw new HttpError(404, 'Slot rencana makan tidak ditemukan.');
    res.json({ slot: updated.rows[0] });
  })
);

router.post(
  '/meal-plans/:id/activate',
  requireAuth,
  asyncHandler(async (req, res) => {
    await query('UPDATE meal_plans SET is_active = FALSE WHERE user_id = $1', [req.user!.sub]);
    const activated = await query(
      'UPDATE meal_plans SET is_active = TRUE WHERE id = $1 AND user_id = $2 RETURNING id',
      [req.params.id, req.user!.sub]
    );
    if (activated.rowCount === 0) throw new HttpError(404, 'Rencana makan tidak ditemukan.');
    res.json({ mealPlan: await getActiveMealPlan(req.user!.sub) });
  })
);

router.patch(
  '/shopping-list/:itemId',
  requireAuth,
  asyncHandler(async (req, res) => {
    const isChecked = z.boolean().parse(req.body?.isChecked);
    const updated = await query(
      `UPDATE shopping_list_items si SET is_checked = $1
       FROM meal_plans p
       WHERE si.meal_plan_id = p.id AND si.id = $2 AND p.user_id = $3
       RETURNING si.*`,
      [isChecked, req.params.itemId, req.user!.sub]
    );
    if (updated.rowCount === 0) throw new HttpError(404, 'Item belanja tidak ditemukan.');
    res.json({
      item: {
        id: updated.rows[0].id,
        name: updated.rows[0].name,
        qty: updated.rows[0].qty_label,
        estimatedPrice: Number(updated.rows[0].estimated_price_idr),
        category: updated.rows[0].category,
        isChecked: Boolean(updated.rows[0].is_checked),
      },
    });
  })
);

export default router;
