import { Router } from 'express';
import { z } from 'zod';
import { query } from '../db/pool';
import { asyncHandler, HttpError } from '../middleware/errorHandler';
import { optionalAuth, requireAuth } from '../middleware/auth';
import { calculateRoute } from '../services/routingService';

const router = Router();

router.get(
  '/nearby',
  optionalAuth,
  asyncHandler(async (req, res) => {
    const lat = Number(req.query.lat ?? 3.5621);
    const lng = Number(req.query.lng ?? 98.6565);
    const radiusMeters = Number(req.query.radius ?? 5000);
    const maxPrice = req.query.maxPrice ? Number(req.query.maxPrice) : null;
    const openOnly = req.query.openOnly === 'true';
    const q = String(req.query.q || '').trim().toLowerCase();

    const params: unknown[] = [lat, lng, radiusMeters];
    const extra: string[] = [];
    if (openOnly) extra.push('w.is_open = TRUE');
    if (maxPrice && Number.isFinite(maxPrice)) {
      params.push(maxPrice);
      extra.push(`w.lowest_price_idr <= $${params.length}`);
    }
    if (q) {
      params.push(`%${q}%`);
      extra.push(`(LOWER(w.name) LIKE $${params.length} OR LOWER(w.categories) LIKE $${params.length} OR LOWER(w.area_tag) LIKE $${params.length})`);
    }
    const whereExtra = extra.length > 0 ? `AND ${extra.join(' AND ')}` : '';

    const budgetCap = maxPrice || 15000;
    params.push(budgetCap);

    const wRes = await query(
      `SELECT w.*,
              pangora_distance_meters($1, $2, w.latitude, w.longitude) AS distance_meters,
              (SELECT COUNT(*)::int FROM warung_menus m WHERE m.warung_id = w.id AND m.price_idr <= $${params.length}) AS budget_fit_count,
              (SELECT array_agg(m.id) FROM warung_menus m WHERE m.warung_id = w.id) AS menu_ids
       FROM warungs w
       WHERE pangora_distance_meters($1, $2, w.latitude, w.longitude) <= $3
       ${whereExtra}
       ORDER BY distance_meters ASC`,
      params
    );

    res.json({
      origin: { lat, lng },
      warungs: wRes.rows.map((w: any) => ({
        id: w.id,
        name: w.name,
        rating: Number(w.rating_avg),
        reviewCount: Number(w.review_count),
        distanceMeters: Number(w.distance_meters),
        walkMinutes: Math.max(1, Math.round(Number(w.distance_meters) / 75)),
        motorMinutes: Math.max(1, Math.round(Number(w.distance_meters) / 350)),
        address: w.address,
        description: w.description,
        areaTag: w.area_tag,
        priceRange: w.price_range,
        lowestPrice: Number(w.lowest_price_idr),
        categories: w.categories,
        openStatus: w.is_open ? `Buka sampai ${w.close_time}` : `Buka besok ${w.open_time}`,
        isOpen: Boolean(w.is_open),
        acceptsQris: Boolean(w.accepts_qris),
        isHalal: Boolean(w.is_halal),
        verificationStatus: w.verification_status,
        hours: w.hours_json || [],
        drawableKey: w.drawable_key,
        latitude: Number(w.latitude),
        longitude: Number(w.longitude),
        mapXFraction: Number(w.map_x_fraction),
        mapYFraction: Number(w.map_y_fraction),
        budgetFitCount: Number(w.budget_fit_count || 0),
        menuIds: w.menu_ids || [],
      })),
    });
  })
);

router.get(
  '/:id',
  asyncHandler(async (req, res) => {
    const lat = Number(req.query.lat ?? 3.5621);
    const lng = Number(req.query.lng ?? 98.6565);

    const wRes = await query(
      `SELECT w.*, pangora_distance_meters($1, $2, w.latitude, w.longitude) AS distance_meters
       FROM warungs w WHERE w.id::text = $3 OR w.slug = $3 LIMIT 1`,
      [lat, lng, req.params.id]
    );
    if (wRes.rowCount === 0) throw new HttpError(404, 'Warung tidak ditemukan.');
    const w = wRes.rows[0];

    const mRes = await query(
      `SELECT m.*, w2.name AS warung_name, w2.close_time
       FROM warung_menus m JOIN warungs w2 ON w2.id = m.warung_id
       WHERE m.warung_id = $1 ORDER BY m.price_idr ASC`,
      [w.id]
    );

    res.json({
      warung: {
        id: w.id,
        name: w.name,
        rating: Number(w.rating_avg),
        reviewCount: Number(w.review_count),
        distanceMeters: Number(w.distance_meters),
        walkMinutes: Math.max(1, Math.round(Number(w.distance_meters) / 75)),
        motorMinutes: Math.max(1, Math.round(Number(w.distance_meters) / 350)),
        address: w.address,
        description: w.description,
        areaTag: w.area_tag,
        priceRange: w.price_range,
        lowestPrice: Number(w.lowest_price_idr),
        categories: w.categories,
        openStatus: w.is_open ? `Buka sampai ${w.close_time}` : `Buka besok ${w.open_time}`,
        isOpen: Boolean(w.is_open),
        acceptsQris: Boolean(w.accepts_qris),
        isHalal: Boolean(w.is_halal),
        verificationStatus: w.verification_status,
        hours: w.hours_json || [],
        drawableKey: w.drawable_key,
        latitude: Number(w.latitude),
        longitude: Number(w.longitude),
      },
      menus: mRes.rows.map((m: any) => ({
        id: m.id,
        title: m.name,
        price: Number(m.price_idr),
        cookCost: Number(m.cook_cost_idr),
        calories: Number(m.calories_kcal),
        proteinG: Math.round(Number(m.protein_g)),
        carbsG: Math.round(Number(m.carbs_g)),
        fatG: Math.round(Number(m.fat_g)),
        rating: Number(m.rating_avg),
        reviewCount: Number(m.review_count),
        distanceMeters: Number(w.distance_meters),
        prepMinutes: Number(m.prep_minutes),
        category: m.category,
        warungId: m.warung_id,
        warungName: m.warung_name,
        badgeLabel: m.badge_label,
        isHemat: Boolean(m.is_hemat),
        drawableKey: m.drawable_key,
      })),
    });
  })
);

router.get(
  '/:id/route',
  asyncHandler(async (req, res) => {
    const mode = req.query.mode === 'motor' ? 'motor' : 'walk';
    const originLat = Number(req.query.originLat ?? 3.5621);
    const originLng = Number(req.query.originLng ?? 98.6565);

    const wRes = await query(
      'SELECT name, latitude, longitude FROM warungs WHERE id::text = $1 OR slug = $1 LIMIT 1',
      [req.params.id]
    );
    if (wRes.rowCount === 0) throw new HttpError(404, 'Warung tidak ditemukan.');
    const w = wRes.rows[0];

    const route = await calculateRoute({
      originLat,
      originLng,
      destLat: Number(w.latitude),
      destLng: Number(w.longitude),
      destName: w.name,
      mode,
    });

    res.json({
      warungName: w.name,
      destination: { lat: Number(w.latitude), lng: Number(w.longitude) },
      ...route,
    });
  })
);

router.post(
  '/proposals',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        warungName: z.string().min(2).max(120),
        address: z.string().min(4).max(250),
        areaTag: z.string().default('Sekitar USU'),
        menuSample: z.string().default(''),
        suggestedPriceIdr: z.number().int().min(1000).default(12000),
        latitude: z.number().default(3.5621),
        longitude: z.number().default(98.6565),
      })
      .parse(req.body);

    const inserted = await query(
      `INSERT INTO warung_proposals (submitted_by, warung_name, address, area_tag, menu_sample, suggested_price_idr, latitude, longitude)
       VALUES ($1,$2,$3,$4,$5,$6,$7,$8) RETURNING *`,
      [req.user!.sub, body.warungName, body.address, body.areaTag, body.menuSample, body.suggestedPriceIdr, body.latitude, body.longitude]
    );
    res.status(201).json({ proposal: inserted.rows[0] });
  })
);

export default router;
