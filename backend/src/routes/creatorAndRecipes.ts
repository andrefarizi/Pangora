import { Router } from 'express';
import { z } from 'zod';
import { query } from '../db/pool';
import { asyncHandler, HttpError } from '../middleware/errorHandler';
import { optionalAuth, requireAuth } from '../middleware/auth';
import { slugify } from '../utils/jwt';
import { timeAgo } from '../utils/dates';

const router = Router();

async function hydrateRecipe(r: any, includeDetails: boolean = true) {
  let ingredients: any[] = [];
  let steps: any[] = [];
  let recookCount = 0;
  let commentCount = 0;

  if (includeDetails) {
    const [ingRes, stRes, rcRes, cmRes] = await Promise.all([
      query(
        `SELECT ri.id, ri.name, ri.amount_label, ri.estimated_price_idr, COALESCE(g.name, 'Bahan utama') AS group_name
         FROM recipe_ingredients ri
         LEFT JOIN recipe_ingredient_groups g ON g.id = ri.group_id
         WHERE ri.recipe_id = $1 ORDER BY ri.sort_order ASC`,
        [r.id]
      ),
      query('SELECT * FROM recipe_steps WHERE recipe_id = $1 ORDER BY step_number ASC', [r.id]),
      query('SELECT COUNT(*)::int AS cnt FROM recooks WHERE recipe_id = $1 AND is_hidden = FALSE', [r.id]),
      query('SELECT COUNT(*)::int AS cnt FROM comments WHERE recipe_id = $1 AND is_hidden = FALSE', [r.id]),
    ]);
    ingredients = ingRes.rows.map((i: any) => ({
      id: i.id,
      name: i.name,
      amount: i.amount_label,
      estimatedPrice: Number(i.estimated_price_idr),
      group: i.group_name,
    }));
    steps = stRes.rows.map((s: any) => ({
      number: Number(s.step_number),
      instruction: s.instruction,
      prepSummary: s.prep_summary,
      timerLabel: s.timer_label,
      durationSeconds: Number(s.duration_seconds),
      photoUrl: s.photo_url || null,
    }));
    recookCount = Number(rcRes.rows[0]?.cnt || 0);
    commentCount = Number(cmRes.rows[0]?.cnt || 0);
  }

  return {
    id: r.id,
    slug: r.slug,
    title: r.title,
    description: r.short_story,
    category: r.category,
    author: {
      id: r.author_id,
      name: r.author_name || 'Kreator Pangora',
      handle: r.author_handle || '@kreator',
      initials: String(r.author_name || 'KP').slice(0, 2).toUpperCase(),
      bio: r.author_bio || '',
    },
    durationMinutes: Number(r.cook_time_minutes),
    costPerPortion: Number(r.estimated_cost_per_serving),
    savingsVsBuy: Number(r.savings_vs_buy),
    difficulty: r.difficulty,
    portions: Number(r.servings),
    cookTool: r.cook_tool,
    rating: Number(r.rating_avg),
    reviewCount: Number(r.review_count),
    recookCount,
    commentCount,
    calories: Number(r.calories_per_serving),
    proteinG: Math.round(Number(r.protein_per_serving)),
    carbsG: Math.round(Number(r.carbs_per_serving)),
    fatG: Math.round(Number(r.fat_per_serving)),
    status: r.status,
    rejectionReason: r.rejection_reason || null,
    isPublic: Boolean(r.is_public),
    viewsCount: Number(r.views_count || 0),
    savesCount: Number(r.saves_count || 0),
    drawableKey: r.drawable_key || 'img_menu_tumis_bayam_tempe_telur',
    coverPhotoUrl: r.cover_photo_url || null,
    timeAgo: timeAgo(r.created_at),
    ingredients,
    steps,
  };
}

router.post(
  '/creator/activate',
  requireAuth,
  asyncHandler(async (req, res) => {
    const uid = req.user!.sub;
    const roleRes = await query('SELECT role FROM users WHERE id = $1', [uid]);
    const currentRole = roleRes.rows[0]?.role;
    const nextRole = currentRole === 'USER' ? 'CREATOR' : currentRole;
    await query('UPDATE users SET is_creator = TRUE, role = $1, updated_at = NOW() WHERE id = $2', [nextRole, uid]);
    res.json({ message: 'Selamat! Mode Kreator Pangora sudah aktif.', role: nextRole, isCreator: true });
  })
);

router.get(
  '/creator/dashboard',
  requireAuth,
  asyncHandler(async (req, res) => {
    const uid = req.user!.sub;
    const recipesRes = await query(
      `SELECT r.*, u.full_name AS author_name, u.handle AS author_handle, u.bio AS author_bio
       FROM recipes r JOIN users u ON u.id = r.author_id
       WHERE r.author_id = $1 ORDER BY r.updated_at DESC`,
      [uid]
    );
    const recipes = await Promise.all(recipesRes.rows.map((r: any) => hydrateRecipe(r, true)));

    const totalViews = recipes.reduce((acc, r) => acc + r.viewsCount, 0);
    const totalSaves = recipes.reduce((acc, r) => acc + r.savesCount, 0);
    const followerRes = await query('SELECT COUNT(*)::int AS cnt FROM user_follows WHERE creator_id = $1', [uid]);

    const activitiesRes = await query(
      `SELECT id, title, body, type, is_unread, created_at FROM notifications
       WHERE user_id = $1 ORDER BY created_at DESC LIMIT 6`,
      [uid]
    );

    res.json({
      kpis: {
        totalRecipes: recipes.length,
        publishedRecipes: recipes.filter((r) => r.status === 'PUBLISHED').length,
        inReviewRecipes: recipes.filter((r) => r.status === 'IN_REVIEW').length,
        totalViews,
        totalSaves,
        totalRecooks: recipes.reduce((acc, r) => acc + r.recookCount, 0),
        followers: Number(followerRes.rows[0]?.cnt || 0),
      },
      recipes,
      activities: activitiesRes.rows.map((a: any) => ({
        id: a.id,
        title: a.title,
        description: a.body,
        timeAgo: timeAgo(a.created_at),
        isUnread: Boolean(a.is_unread),
        isRecook: a.type === 'recipe' && String(a.title).startsWith('Recook'),
      })),
    });
  })
);

router.get(
  '/recipes/feed',
  optionalAuth,
  asyncHandler(async (req, res) => {
    const q = String(req.query.q || '').trim().toLowerCase();
    const category = String(req.query.category || '').trim();
    const params: unknown[] = [];
    const conds: string[] = ["r.status = 'PUBLISHED'", 'r.is_public = TRUE'];

    if (q) {
      params.push(`%${q}%`);
      conds.push(`(LOWER(r.title) LIKE $${params.length} OR LOWER(r.short_story) LIKE $${params.length})`);
    }
    if (category && category !== 'Semua') {
      params.push(category);
      conds.push(`r.category = $${params.length}`);
    }

    const resDb = await query(
      `SELECT r.*, u.full_name AS author_name, u.handle AS author_handle, u.bio AS author_bio
       FROM recipes r JOIN users u ON u.id = r.author_id
       WHERE ${conds.join(' AND ')}
       ORDER BY r.created_at DESC
       LIMIT 50`,
      params
    );

    const recipes = await Promise.all(resDb.rows.map((r: any) => hydrateRecipe(r, true)));
    res.json({ recipes });
  })
);

router.get(
  '/recipes/:id',
  optionalAuth,
  asyncHandler(async (req, res) => {
    const resDb = await query(
      `SELECT r.*, u.full_name AS author_name, u.handle AS author_handle, u.bio AS author_bio
       FROM recipes r JOIN users u ON u.id = r.author_id
       WHERE r.id::text = $1 OR r.slug = $1 LIMIT 1`,
      [req.params.id]
    );
    const found = resDb.rows[0] as any;
    const isAuthor = found && req.user?.sub === found.author_id;
    // Draf dan resep privat hanya boleh dibuka pembuatnya.
    if (!found || (!isAuthor && (found.status !== 'PUBLISHED' || !found.is_public))) {
      throw new HttpError(404, 'Resep tidak ditemukan.');
    }
    if (!isAuthor) await query('UPDATE recipes SET views_count = views_count + 1 WHERE id = $1', [found.id]);
    res.json({ recipe: await hydrateRecipe(resDb.rows[0], true) });
  })
);

const recipeDraftSchema = z.object({
  title: z.string().min(2).max(160),
  shortStory: z.string().max(1000).default(''),
  category: z.string().default('Hemat'),
  difficulty: z.string().default('Mudah'),
  servings: z.number().int().min(1).max(20).default(2),
  cookTimeMinutes: z.number().int().min(1).max(300).default(20),
  cookTool: z.enum(['STOVE', 'RICE_COOKER', 'NO_COOK']).default('STOVE'),
  estimatedCostPerServing: z.number().int().min(0).default(6500),
  coverPhotoUrl: z.string().optional(),
  drawableKey: z.string().optional(),
  isPublic: z.boolean().default(true),
  ingredients: z
    .array(
      z.object({
        name: z.string().min(1),
        amount: z.string().default('secukupnya'),
        estimatedPrice: z.number().int().min(0).default(2000),
        group: z.string().default('Bahan utama'),
      })
    )
    .optional(),
  steps: z
    .array(
      z.object({
        instruction: z.string().min(1),
        prepSummary: z.string().default(''),
        timerLabel: z.string().default('Timer memasak'),
        durationSeconds: z.number().int().min(0).default(180),
      })
    )
    .optional(),
});

async function insertIngredients(
  recipeId: string,
  ingredients: Array<{ name: string; amount: string; estimatedPrice: number; group: string }>
) {
  const groupIds = new Map<string, string>();
  for (let i = 0; i < ingredients.length; i++) {
    const ing = ingredients[i];
    let groupId = groupIds.get(ing.group);
    if (!groupId) {
      const grpRes = await query<{ id: string }>(
        'INSERT INTO recipe_ingredient_groups (recipe_id, name, sort_order) VALUES ($1,$2,$3) RETURNING id',
        [recipeId, ing.group, groupIds.size]
      );
      groupId = grpRes.rows[0].id;
      groupIds.set(ing.group, groupId);
    }
    await query(
      `INSERT INTO recipe_ingredients (group_id, recipe_id, name, amount_label, estimated_price_idr, sort_order)
       VALUES ($1,$2,$3,$4,$5,$6)`,
      [groupId, recipeId, ing.name, ing.amount, ing.estimatedPrice, i]
    );
  }
}

router.post(
  '/recipes',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = recipeDraftSchema.parse(req.body);
    const uid = req.user!.sub;
    const totalCost = body.ingredients
      ? body.ingredients.reduce((a, b) => a + b.estimatedPrice, 0)
      : body.estimatedCostPerServing * body.servings;
    const costPerServing = Math.round(totalCost / Math.max(1, body.servings));

    const inserted = await query(
      `INSERT INTO recipes (
         slug, author_id, title, short_story, cover_photo_url, category, difficulty,
         servings, cook_time_minutes, cook_tool, estimated_cost_per_serving,
         savings_vs_buy, is_public, drawable_key, rating_avg, status
       ) VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11,$12,$13,$14,0,'DRAFT')
       RETURNING *`,
      [
        slugify(body.title),
        uid,
        body.title,
        body.shortStory,
        body.coverPhotoUrl || null,
        body.category,
        body.difficulty,
        body.servings,
        body.cookTimeMinutes,
        body.cookTool,
        costPerServing || body.estimatedCostPerServing,
        Math.max(0, 15000 - (costPerServing || body.estimatedCostPerServing)),
        body.isPublic,
        body.drawableKey || 'img_menu_tanpa_foto',
      ]
    );
    const recipeId = inserted.rows[0].id;

    if (body.ingredients && body.ingredients.length > 0) {
      await insertIngredients(recipeId, body.ingredients);
    }

    if (body.steps && body.steps.length > 0) {
      for (let i = 0; i < body.steps.length; i++) {
        const st = body.steps[i];
        await query(
          `INSERT INTO recipe_steps (recipe_id, step_number, instruction, prep_summary, timer_label, duration_seconds)
           VALUES ($1,$2,$3,$4,$5,$6)`,
          [recipeId, i + 1, st.instruction, st.prepSummary, st.timerLabel, st.durationSeconds]
        );
      }
    }

    const full = await query(
      `SELECT r.*, u.full_name AS author_name, u.handle AS author_handle, u.bio AS author_bio
       FROM recipes r JOIN users u ON u.id = r.author_id WHERE r.id = $1`,
      [recipeId]
    );
    res.status(201).json({ recipe: await hydrateRecipe(full.rows[0], true) });
  })
);

router.patch(
  '/recipes/:id',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = recipeDraftSchema.partial().parse(req.body);
    const existing = await query('SELECT * FROM recipes WHERE id = $1 AND author_id = $2', [req.params.id, req.user!.sub]);
    if (existing.rowCount === 0) throw new HttpError(404, 'Draf resep tidak ditemukan.');

    await query(
      `UPDATE recipes SET
         title = COALESCE($1, title),
         short_story = COALESCE($2, short_story),
         category = COALESCE($3, category),
         difficulty = COALESCE($4, difficulty),
         servings = COALESCE($5, servings),
         cook_time_minutes = COALESCE($6, cook_time_minutes),
         cook_tool = COALESCE($7, cook_tool),
         estimated_cost_per_serving = COALESCE($8, estimated_cost_per_serving),
         cover_photo_url = COALESCE($9, cover_photo_url),
         is_public = COALESCE($10, is_public),
         updated_at = NOW()
       WHERE id = $11`,
      [
        body.title ?? null,
        body.shortStory ?? null,
        body.category ?? null,
        body.difficulty ?? null,
        body.servings ?? null,
        body.cookTimeMinutes ?? null,
        body.cookTool ?? null,
        body.estimatedCostPerServing ?? null,
        body.coverPhotoUrl ?? null,
        body.isPublic ?? null,
        req.params.id,
      ]
    );

    if (body.ingredients) {
      await query('DELETE FROM recipe_ingredient_groups WHERE recipe_id = $1', [req.params.id]);
      await insertIngredients(req.params.id, body.ingredients);
    }

    if (body.steps) {
      await query('DELETE FROM recipe_steps WHERE recipe_id = $1', [req.params.id]);
      for (let i = 0; i < body.steps.length; i++) {
        const st = body.steps[i];
        await query(
          `INSERT INTO recipe_steps (recipe_id, step_number, instruction, prep_summary, timer_label, duration_seconds)
           VALUES ($1,$2,$3,$4,$5,$6)`,
          [req.params.id, i + 1, st.instruction, st.prepSummary, st.timerLabel, st.durationSeconds]
        );
      }
    }

    const full = await query(
      `SELECT r.*, u.full_name AS author_name, u.handle AS author_handle, u.bio AS author_bio
       FROM recipes r JOIN users u ON u.id = r.author_id WHERE r.id = $1`,
      [req.params.id]
    );
    res.json({ recipe: await hydrateRecipe(full.rows[0], true) });
  })
);

router.post(
  '/recipes/:id/submit',
  requireAuth,
  asyncHandler(async (req, res) => {
    const updated = await query(
      `UPDATE recipes SET status = 'IN_REVIEW', rejection_reason = NULL, updated_at = NOW()
       WHERE id = $1 AND author_id = $2 RETURNING *`,
      [req.params.id, req.user!.sub]
    );
    if (updated.rowCount === 0) throw new HttpError(404, 'Resep tidak ditemukan.');

    await query(
      `INSERT INTO notifications (user_id, group_label, type, title, body, is_unread, ref_id)
       VALUES ($1,'Hari ini','recipe','Resepmu sedang ditinjau',$2,true,$3)`,
      [req.user!.sub, `"${updated.rows[0].title}" sedang diperiksa tim Pangora. Biasanya selesai kurang dari 24 jam.`, updated.rows[0].id]
    );

    res.json({ message: 'Resep berhasil dikirim untuk ditinjau moderator.', status: 'IN_REVIEW', recipeId: updated.rows[0].id });
  })
);

export default router;
