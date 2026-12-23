import fs from 'fs';
import { Router } from 'express';
import { z } from 'zod';
import { query } from '../db/pool';
import { asyncHandler } from '../middleware/errorHandler';
import { optionalAuth } from '../middleware/auth';
import { uploadImage } from '../utils/upload';
import { detectIngredientsFromImage } from '../services/visionService';
import { matchRecipesByIngredients } from '../services/recipeMatchService';

const router = Router();

router.post(
  '/scan/detect',
  uploadImage.single('image'),
  asyncHandler(async (req, res) => {
    const hintsRaw = req.body?.hints;
    const hints = Array.isArray(hintsRaw)
      ? hintsRaw.map(String)
      : typeof hintsRaw === 'string' && hintsRaw.trim().length > 0
        ? hintsRaw.split(',').map((s) => s.trim()).filter(Boolean)
        : undefined;

    try {
      const result = await detectIngredientsFromImage({
        filePath: req.file?.path,
        mimeType: req.file?.mimetype,
        base64Image: typeof req.body?.base64Image === 'string' ? req.body.base64Image : undefined,
        hints,
      });
      res.json(result);
    } finally {
      // Foto scan hanya dipakai untuk deteksi, jadi tidak disimpan di server.
      if (req.file) await fs.promises.unlink(req.file.path).catch(() => undefined);
    }
  })
);

router.post(
  '/scan/match-recipes',
  optionalAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        ingredients: z.array(z.string()).default([]),
        remainingDailyBudget: z.number().int().min(0).optional(),
      })
      .parse(req.body);

    let remaining = body.remainingDailyBudget ?? 15000;
    if (req.user && body.remainingDailyBudget === undefined) {
      const budRes = await query('SELECT daily_budget_idr FROM budget_configs WHERE user_id = $1', [req.user.sub]);
      const expRes = await query(
        'SELECT COALESCE(SUM(amount_idr),0)::int AS spent FROM expense_logs WHERE user_id = $1 AND spent_date = CURRENT_DATE',
        [req.user.sub]
      );
      const daily = Number(budRes.rows[0]?.daily_budget_idr ?? 25000);
      remaining = Math.max(0, daily - Number(expRes.rows[0]?.spent ?? 0));
    }

    const matches = await matchRecipesByIngredients({
      ingredientNames: body.ingredients,
      remainingDailyBudget: remaining,
    });

    res.json({
      remainingDailyBudget: remaining,
      formula: '0.65 * overlap + 0.35 * max(0, 1 - missingCost / remainingDailyBudget)',
      recipes: matches,
    });
  })
);

router.get(
  '/ingredients',
  asyncHandler(async (req, res) => {
    const q = String(req.query.q || '').trim().toLowerCase();
    const result = q
      ? await query(
          'SELECT * FROM ingredients WHERE LOWER(name) LIKE $1 OR LOWER(category) LIKE $1 ORDER BY name ASC',
          [`%${q}%`]
        )
      : await query('SELECT * FROM ingredients ORDER BY category ASC, name ASC');

    res.json({
      ingredients: result.rows.map((i: any) => ({
        id: i.id,
        name: i.name,
        category: i.category,
        defaultUnit: i.default_unit,
        avgPriceIdr: Number(i.avg_price_idr),
        caloriesPer100g: Number(i.calories_per_100g),
        proteinPer100g: Number(i.protein_per_100g),
        carbsPer100g: Number(i.carbs_per_100g),
        fatPer100g: Number(i.fat_per_100g),
        tkpiCode: i.tkpi_code,
      })),
    });
  })
);

export default router;
