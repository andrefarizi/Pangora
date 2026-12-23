import { Router } from 'express';
import { z } from 'zod';
import { query } from '../db/pool';
import { asyncHandler, HttpError } from '../middleware/errorHandler';
import { optionalAuth, requireAuth } from '../middleware/auth';
import { openInfo } from '../utils/openHours';
import { timeAgo } from '../utils/dates';

const router = Router();

function formatMenu(m: any) {
  return {
    id: m.id,
    slug: m.slug,
    title: m.name,
    price: Number(m.price_idr),
    cookCost: Number(m.cook_cost_idr),
    calories: Number(m.calories_kcal),
    proteinG: Math.round(Number(m.protein_g)),
    carbsG: Math.round(Number(m.carbs_g)),
    fatG: Math.round(Number(m.fat_g)),
    fiberG: Math.round(Number(m.fiber_g)),
    rating: Number(m.rating_avg),
    reviewCount: Number(m.review_count),
    distanceMeters: Number(m.distance_meters ?? 250),
    prepMinutes: Number(m.prep_minutes),
    category: m.category,
    warungId: m.warung_id,
    warungName: m.warung_name,
    openUntil: m.close_time || '21.00',
    badgeLabel: m.badge_label,
    isHemat: Boolean(m.is_hemat),
    linkedRecipeId: m.linked_recipe_id || null,
    drawableKey: m.drawable_key,
    photoUrl: m.photo_url || null,
    tags: Array.isArray(m.tags) ? m.tags : [],
  };
}

router.get(
  '/home',
  optionalAuth,
  asyncHandler(async (req, res) => {
    let lat = Number(req.query.lat ?? 3.5621);
    let lng = Number(req.query.lng ?? 98.6565);
    let dailyBudget = 25000;
    let spentToday = 0;
    let mealsLoggedCount = 0;
    let unreadNotificationCount = 0;
    let activeLocation = { label: 'Lokasi belum diatur', addressDetail: 'Atur alamatmu untuk melihat warung terdekat', latitude: lat, longitude: lng };

    if (req.user) {
      const uid = req.user.sub;
      const locRes = await query(
        'SELECT label, address_detail, latitude, longitude FROM user_locations WHERE user_id = $1 AND is_active = TRUE LIMIT 1',
        [uid]
      );
      if (locRes.rowCount && locRes.rowCount > 0) {
        const l = locRes.rows[0];
        lat = Number(l.latitude);
        lng = Number(l.longitude);
        activeLocation = { label: l.label, addressDetail: l.address_detail, latitude: lat, longitude: lng };
      }
      const budRes = await query('SELECT daily_budget_idr FROM budget_configs WHERE user_id = $1', [uid]);
      if (budRes.rowCount && budRes.rowCount > 0) dailyBudget = Number(budRes.rows[0].daily_budget_idr);

      const expRes = await query(
        'SELECT COALESCE(SUM(amount_idr),0)::int AS spent, COUNT(*)::int AS cnt FROM expense_logs WHERE user_id = $1 AND spent_date = CURRENT_DATE',
        [uid]
      );
      spentToday = Number(expRes.rows[0].spent);
      mealsLoggedCount = Number(expRes.rows[0].cnt);

      const notifRes = await query(
        'SELECT COUNT(*)::int AS cnt FROM notifications WHERE user_id = $1 AND is_unread = TRUE',
        [uid]
      );
      unreadNotificationCount = Number(notifRes.rows[0].cnt);
    }

    const menusRes = await query(
      `SELECT m.*, w.name AS warung_name, w.close_time,
              pangora_distance_meters($1, $2, w.latitude, w.longitude) AS distance_meters
       FROM warung_menus m
       JOIN warungs w ON w.id = m.warung_id
       ORDER BY m.is_hemat DESC, distance_meters ASC
       LIMIT 50`,
      [lat, lng]
    );

    const warungsRes = await query(
      `SELECT w.*, pangora_distance_meters($1, $2, w.latitude, w.longitude) AS distance_meters
       FROM warungs w
       ORDER BY distance_meters ASC
       LIMIT 10`,
      [lat, lng]
    );

    const bannersRes = await query('SELECT * FROM home_banners WHERE is_active = TRUE ORDER BY sort_order ASC');
    const challengeRes = await query('SELECT * FROM weekly_challenges WHERE is_active = TRUE ORDER BY created_at DESC LIMIT 1');

    res.json({
      activeLocation,
      budget: {
        dailyBudget,
        spentToday,
        remainingToday: Math.max(0, dailyBudget - spentToday),
        mealsLoggedCount,
      },
      unreadNotificationCount,
      recommendedMenus: menusRes.rows.map(formatMenu),
      nearbyWarungs: warungsRes.rows.map((w: any) => ({
        id: w.id,
        name: w.name,
        rating: Number(w.rating_avg),
        reviewCount: Number(w.review_count),
        distanceMeters: Number(w.distance_meters),
        walkMinutes: Math.max(1, Math.round(Number(w.distance_meters) / 75)),
        motorMinutes: Math.max(1, Math.round(Number(w.distance_meters) / 350)),
        address: w.address,
        description: w.description,
        priceRange: w.price_range,
        lowestPrice: Number(w.lowest_price_idr),
        categories: w.categories,
        ...openInfo(w),
        hours: w.hours_json || [],
        drawableKey: w.drawable_key,
        latitude: Number(w.latitude),
        longitude: Number(w.longitude),
        mapXFraction: Number(w.map_x_fraction),
        mapYFraction: Number(w.map_y_fraction),
      })),
      banners: bannersRes.rows,
      activeChallenge: challengeRes.rows[0] || null,
    });
  })
);

router.get(
  '/menus/search',
  asyncHandler(async (req, res) => {
    const q = String(req.query.q || '').trim().toLowerCase();
    const category = String(req.query.category || '').trim();
    const maxPrice = req.query.maxPrice ? Number(req.query.maxPrice) : null;
    const minRating = req.query.minRating ? Number(req.query.minRating) : null;
    const sort = String(req.query.sort || 'terdekat');
    const lat = Number(req.query.lat ?? 3.5621);
    const lng = Number(req.query.lng ?? 98.6565);

    const conditions: string[] = [];
    const params: unknown[] = [lat, lng];

    if (q && q !== 'semua') {
      params.push(`%${q}%`);
      conditions.push(`(LOWER(m.name) LIKE $${params.length} OR LOWER(m.category) LIKE $${params.length} OR LOWER(w.name) LIKE $${params.length} OR LOWER(m.tags::text) LIKE $${params.length})`);
    }
    if (category && category !== 'Semua') {
      params.push(`%${category.toLowerCase()}%`);
      conditions.push(`(LOWER(m.category) LIKE $${params.length} OR LOWER(m.tags::text) LIKE $${params.length})`);
    }
    if (maxPrice && Number.isFinite(maxPrice)) {
      params.push(maxPrice);
      conditions.push(`m.price_idr <= $${params.length}`);
    }
    if (minRating && Number.isFinite(minRating)) {
      params.push(minRating);
      conditions.push(`m.rating_avg >= $${params.length}`);
    }

    const whereClause = conditions.length > 0 ? `WHERE ${conditions.join(' AND ')}` : '';
    const orderBy =
      sort === 'termurah'
        ? 'm.price_idr ASC'
        : sort === 'rating'
          ? 'm.rating_avg DESC'
          : sort === 'kalori'
            ? 'm.calories_kcal ASC'
            : 'distance_meters ASC';

    const result = await query(
      `SELECT m.*, w.name AS warung_name, w.close_time,
              pangora_distance_meters($1, $2, w.latitude, w.longitude) AS distance_meters
       FROM warung_menus m
       JOIN warungs w ON w.id = m.warung_id
       ${whereClause}
       ORDER BY ${orderBy}
       LIMIT 50`,
      params
    );

    res.json({ menus: result.rows.map(formatMenu), total: result.rowCount });
  })
);

router.get(
  '/menus/:id',
  asyncHandler(async (req, res) => {
    const id = req.params.id;
    const lat = Number(req.query.lat ?? 3.5621);
    const lng = Number(req.query.lng ?? 98.6565);

    const mRes = await query(
      `SELECT m.*, w.name AS warung_name, w.close_time, w.address AS warung_address,
              pangora_distance_meters($1, $2, w.latitude, w.longitude) AS distance_meters
       FROM warung_menus m
       JOIN warungs w ON w.id = m.warung_id
       WHERE m.id::text = $3 OR m.slug = $3
       LIMIT 1`,
      [lat, lng, id]
    );
    if (mRes.rowCount === 0) throw new HttpError(404, 'Menu tidak ditemukan.');
    const menu = formatMenu(mRes.rows[0]);

    const otherWarungs = await query(
      `SELECT w.id, w.name, w.rating_avg, w.review_count, w.address, w.price_range, w.lowest_price_idr, w.categories, w.is_open, w.open_time, w.close_time, w.hours_json, w.drawable_key,
              pangora_distance_meters($1, $2, w.latitude, w.longitude) AS distance_meters
       FROM warungs w ORDER BY distance_meters ASC LIMIT 4`,
      [lat, lng]
    );

    res.json({
      menu,
      warungs: otherWarungs.rows.map((w: any) => ({ ...w, ...openInfo(w) })),
    });
  })
);

router.get(
  '/menus/:id/reviews',
  asyncHandler(async (req, res) => {
    const revRes = await query(
      `SELECT r.id, r.rating, r.comment, r.tags, r.photo_url, r.created_at, u.full_name AS user_name
       FROM reviews r
       JOIN users u ON u.id = r.user_id
       WHERE r.menu_id::text = $1 AND r.is_hidden = FALSE
       ORDER BY r.created_at DESC`,
      [req.params.id]
    );
    res.json({
      reviews: revRes.rows.map((r: any) => ({
        id: r.id,
        userName: r.user_name,
        initials: String(r.user_name).slice(0, 2).toUpperCase(),
        rating: Number(r.rating),
        dateLabel: timeAgo(r.created_at),
        comment: r.comment,
        tags: r.tags || [],
        photoUrl: r.photo_url || null,
      })),
    });
  })
);

router.post(
  '/menus/:id/reviews',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        rating: z.number().int().min(1).max(5),
        comment: z.string().trim().min(3).max(600),
        tags: z.array(z.string()).default([]),
        photoUrl: z.string().optional(),
      })
      .parse(req.body);

    const mRes = await query('SELECT id, warung_id FROM warung_menus WHERE id::text = $1 OR slug = $1 LIMIT 1', [req.params.id]);
    if (mRes.rowCount === 0) throw new HttpError(404, 'Menu tidak ditemukan.');

    const inserted = await query(
      `INSERT INTO reviews (user_id, menu_id, warung_id, rating, comment, tags, photo_url)
       VALUES ($1,$2,$3,$4,$5,$6::jsonb,$7)
       RETURNING *`,
      [req.user!.sub, mRes.rows[0].id, mRes.rows[0].warung_id, body.rating, body.comment, JSON.stringify(body.tags), body.photoUrl || null]
    );

    await query(
      `UPDATE warung_menus SET
         review_count = review_count + 1,
         rating_avg = ROUND(((rating_avg * review_count + $1) / (review_count + 1))::numeric, 2)
       WHERE id = $2`,
      [body.rating, mRes.rows[0].id]
    );

    res.status(201).json({ review: inserted.rows[0] });
  })
);

export default router;
