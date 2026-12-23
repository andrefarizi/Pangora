import { Router } from 'express';
import { z } from 'zod';
import { query } from '../db/pool';
import { asyncHandler, HttpError } from '../middleware/errorHandler';
import { requireAuth } from '../middleware/auth';
import { uploadImage } from '../utils/upload';
import { getUserStats, syncBadges } from '../services/userStatsService';

const router = Router();

async function fetchFullProfile(userId: string) {
  const userRes = await query('SELECT * FROM users WHERE id = $1', [userId]);
  if (userRes.rowCount === 0) throw new HttpError(404, 'Profil tidak ditemukan.');
  const u = userRes.rows[0];

  const prefsRes = await query('SELECT * FROM user_preferences WHERE user_id = $1', [userId]);
  const prefs = prefsRes.rows[0] || {};

  const budgetRes = await query('SELECT * FROM budget_configs WHERE user_id = $1', [userId]);
  const budget = budgetRes.rows[0] || {};

  const locsRes = await query(
    'SELECT id, label, address_detail, area_tag, latitude, longitude, is_active FROM user_locations WHERE user_id = $1 ORDER BY is_active DESC, created_at ASC',
    [userId]
  );

  const stats = await getUserStats(userId);
  await syncBadges(userId, stats);
  const badgeCntRes = await query(
    'SELECT COUNT(*)::int AS cnt FROM user_badges WHERE user_id = $1 AND unlocked = TRUE',
    [userId]
  );

  const activeLoc = locsRes.rows.find((l: any) => l.is_active) || locsRes.rows[0] || {
    label: 'Lokasi belum diatur',
    address_detail: 'Atur alamatmu untuk melihat warung terdekat',
    latitude: 3.5621,
    longitude: 98.6565,
  };

  return {
    id: u.id,
    name: u.full_name,
    email: u.email,
    phone: u.phone || '',
    handle: u.handle || '',
    bio: u.bio || '',
    avatarUrl: u.avatar_url || null,
    role: u.role,
    isCreator: Boolean(u.is_creator),
    onboardingCompleted: Boolean(u.onboarding_completed),
    streakDays: stats.streakDays,
    badgeCount: Number(badgeCntRes.rows[0]?.cnt || 0),
    monthlySaved: stats.monthlySaved,
    profileType: prefs.profile_type || 'ANAK_KOS',
    livingPlace: prefs.living_place || 'Kos / asrama',
    dietaryPreferences: prefs.restrictions || ['Halal'],
    allergies: prefs.allergies || [],
    spiceLevel: prefs.spice_level || 'Sedang',
    remindersMasterEnabled: prefs.reminders_master_enabled ?? true,
    reminderSchedule: prefs.reminder_schedule || [],
    activeLocation: {
      id: activeLoc.id || null,
      label: activeLoc.label,
      addressDetail: activeLoc.address_detail,
      latitude: Number(activeLoc.latitude),
      longitude: Number(activeLoc.longitude),
    },
    locations: locsRes.rows.map((l: any) => ({
      id: l.id,
      title: l.label,
      subtitle: l.address_detail,
      areaTag: l.area_tag,
      latitude: Number(l.latitude),
      longitude: Number(l.longitude),
      isSelected: Boolean(l.is_active),
    })),
    budget: {
      isMonthly: Boolean(budget.is_monthly),
      dailyBudget: Number(budget.daily_budget_idr ?? 25000),
      monthlyBudget: Number(budget.monthly_budget_idr ?? 750000),
      breakfastPercent: Number(budget.breakfast_percent ?? 30),
      lunchPercent: Number(budget.lunch_percent ?? 40),
      dinnerPercent: Number(budget.dinner_percent ?? 30),
      endOfMonthMode: budget.end_of_month_mode ?? true,
    },
  };
}

router.get(
  '/me',
  requireAuth,
  asyncHandler(async (req, res) => {
    res.json(await fetchFullProfile(req.user!.sub));
  })
);

router.patch(
  '/me/profile',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        name: z.string().trim().min(2).max(100).optional(),
        email: z.string().email().optional(),
        phone: z.string().max(30).optional(),
        bio: z.string().max(400).optional(),
        livingPlace: z.string().max(80).optional(),
        avatarUrl: z.string().max(500).optional(),
      })
      .parse(req.body);

    const uid = req.user!.sub;
    if (body.email) {
      const taken = await query('SELECT 1 FROM users WHERE email = $1 AND id <> $2', [body.email.toLowerCase(), uid]);
      if (taken.rowCount && taken.rowCount > 0) throw new HttpError(409, 'Email sudah dipakai akun lain.');
    }
    if (body.name || body.email || body.phone !== undefined || body.bio !== undefined || body.avatarUrl !== undefined) {
      await query(
        `UPDATE users SET
           full_name = COALESCE($1, full_name),
           email = COALESCE($2, email),
           phone = COALESCE($3, phone),
           bio = COALESCE($4, bio),
           avatar_url = COALESCE($5, avatar_url),
           updated_at = NOW()
         WHERE id = $6`,
        [body.name ?? null, body.email?.toLowerCase() ?? null, body.phone ?? null, body.bio ?? null, body.avatarUrl ?? null, uid]
      );
    }
    if (body.livingPlace !== undefined) {
      await query(
        `INSERT INTO user_preferences (user_id, living_place) VALUES ($1,$2)
         ON CONFLICT (user_id) DO UPDATE SET living_place = EXCLUDED.living_place, updated_at = NOW()`,
        [uid, body.livingPlace]
      );
    }
    res.json(await fetchFullProfile(uid));
  })
);

router.put(
  '/me/preferences',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        profileType: z.enum(['ANAK_KOS', 'KELUARGA']).optional(),
        livingPlace: z.string().max(80).optional(),
        restrictions: z.array(z.string()).optional(),
        allergies: z.array(z.string()).optional(),
        spiceLevel: z.string().max(40).optional(),
        remindersMasterEnabled: z.boolean().optional(),
        reminderSchedule: z.array(z.any()).optional(),
      })
      .parse(req.body);

    const uid = req.user!.sub;
    await query(
      `INSERT INTO user_preferences (user_id, profile_type, living_place, restrictions, allergies, spice_level, reminders_master_enabled, reminder_schedule)
       VALUES ($1, COALESCE($2,'ANAK_KOS'), COALESCE($3,'Kos / asrama'), COALESCE($4::jsonb,'["Halal"]'::jsonb), COALESCE($5::jsonb,'[]'::jsonb), COALESCE($6,'Sedang'), COALESCE($7,true), COALESCE($8::jsonb,'[]'::jsonb))
       ON CONFLICT (user_id) DO UPDATE SET
         profile_type = COALESCE($2, user_preferences.profile_type),
         living_place = COALESCE($3, user_preferences.living_place),
         restrictions = COALESCE($4::jsonb, user_preferences.restrictions),
         allergies = COALESCE($5::jsonb, user_preferences.allergies),
         spice_level = COALESCE($6, user_preferences.spice_level),
         reminders_master_enabled = COALESCE($7, user_preferences.reminders_master_enabled),
         reminder_schedule = COALESCE($8::jsonb, user_preferences.reminder_schedule),
         updated_at = NOW()`,
      [
        uid,
        body.profileType ?? null,
        body.livingPlace ?? null,
        body.restrictions ? JSON.stringify(body.restrictions) : null,
        body.allergies ? JSON.stringify(body.allergies) : null,
        body.spiceLevel ?? null,
        body.remindersMasterEnabled ?? null,
        body.reminderSchedule ? JSON.stringify(body.reminderSchedule) : null,
      ]
    );
    res.json(await fetchFullProfile(uid));
  })
);

router.get(
  '/me/locations',
  requireAuth,
  asyncHandler(async (req, res) => {
    const locs = await query(
      'SELECT id, label AS title, address_detail AS subtitle, area_tag, latitude, longitude, is_active AS "isSelected" FROM user_locations WHERE user_id = $1 ORDER BY is_active DESC, created_at ASC',
      [req.user!.sub]
    );
    res.json({ locations: locs.rows });
  })
);

router.put(
  '/me/locations',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        id: z.string().uuid().optional(),
        label: z.string().min(1).max(120),
        addressDetail: z.string().min(1).max(250),
        areaTag: z.string().max(80).default('Sekitar Kampus USU'),
        latitude: z.number().min(-90).max(90).default(3.5621),
        longitude: z.number().min(-180).max(180).default(98.6565),
      })
      .parse(req.body);

    const uid = req.user!.sub;
    await query('UPDATE user_locations SET is_active = FALSE WHERE user_id = $1', [uid]);
    let locId = body.id;
    if (locId) {
      const updated = await query(
        `UPDATE user_locations SET label=$1, address_detail=$2, area_tag=$3, latitude=$4, longitude=$5, is_active=TRUE
         WHERE id=$6 AND user_id=$7 RETURNING id`,
        [body.label, body.addressDetail, body.areaTag, body.latitude, body.longitude, locId, uid]
      );
      if (updated.rowCount === 0) locId = undefined;
    }
    if (!locId) {
      const inserted = await query(
        `INSERT INTO user_locations (user_id, label, address_detail, area_tag, latitude, longitude, is_active)
         VALUES ($1,$2,$3,$4,$5,$6,TRUE) RETURNING id`,
        [uid, body.label, body.addressDetail, body.areaTag, body.latitude, body.longitude]
      );
      locId = inserted.rows[0].id;
    }
    res.json(await fetchFullProfile(uid));
  })
);

router.put(
  '/me/onboarding',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        profileType: z.enum(['ANAK_KOS', 'KELUARGA']).default('ANAK_KOS'),
        livingPlace: z.string().default('Kos / asrama'),
        isMonthly: z.boolean().default(false),
        dailyBudget: z.number().int().min(5000).default(25000),
        monthlyBudget: z.number().int().min(50000).default(750000),
        breakfastPercent: z.number().int().min(0).max(100).default(30),
        lunchPercent: z.number().int().min(0).max(100).default(40),
        dinnerPercent: z.number().int().min(0).max(100).default(30),
        endOfMonthMode: z.boolean().default(true),
        restrictions: z.array(z.string()).default(['Halal']),
        allergies: z.array(z.string()).default([]),
        spiceLevel: z.string().default('Sedang'),
        reminderSchedule: z.array(z.any()).optional(),
        addressLabel: z.string().default('Lokasi belum diatur'),
        addressDetail: z.string().default('Atur alamatmu untuk melihat warung terdekat'),
        latitude: z.number().default(3.5621),
        longitude: z.number().default(98.6565),
      })
      .parse(req.body);

    const uid = req.user!.sub;
    await query(
      `INSERT INTO user_preferences (user_id, profile_type, living_place, restrictions, allergies, spice_level, reminder_schedule)
       VALUES ($1,$2,$3,$4::jsonb,$5::jsonb,$6,$7::jsonb)
       ON CONFLICT (user_id) DO UPDATE SET
         profile_type=EXCLUDED.profile_type, living_place=EXCLUDED.living_place,
         restrictions=EXCLUDED.restrictions, allergies=EXCLUDED.allergies,
         spice_level=EXCLUDED.spice_level, reminder_schedule=EXCLUDED.reminder_schedule, updated_at=NOW()`,
      [uid, body.profileType, body.livingPlace, JSON.stringify(body.restrictions), JSON.stringify(body.allergies), body.spiceLevel, JSON.stringify(body.reminderSchedule || [])]
    );
    await query(
      `INSERT INTO budget_configs (user_id, is_monthly, daily_budget_idr, monthly_budget_idr, breakfast_percent, lunch_percent, dinner_percent, end_of_month_mode)
       VALUES ($1,$2,$3,$4,$5,$6,$7,$8)
       ON CONFLICT (user_id) DO UPDATE SET
         is_monthly=EXCLUDED.is_monthly, daily_budget_idr=EXCLUDED.daily_budget_idr,
         monthly_budget_idr=EXCLUDED.monthly_budget_idr, breakfast_percent=EXCLUDED.breakfast_percent,
         lunch_percent=EXCLUDED.lunch_percent, dinner_percent=EXCLUDED.dinner_percent,
         end_of_month_mode=EXCLUDED.end_of_month_mode, updated_at=NOW()`,
      [uid, body.isMonthly, body.dailyBudget, body.monthlyBudget, body.breakfastPercent, body.lunchPercent, body.dinnerPercent, body.endOfMonthMode]
    );
    await query('UPDATE user_locations SET is_active = FALSE WHERE user_id = $1', [uid]);
    await query(
      `INSERT INTO user_locations (user_id, label, address_detail, area_tag, latitude, longitude, is_active)
       VALUES ($1,$2,$3,'Sekitar Kampus USU',$4,$5,TRUE)`,
      [uid, body.addressLabel, body.addressDetail, body.latitude, body.longitude]
    );
    await query('UPDATE users SET onboarding_completed = TRUE, updated_at = NOW() WHERE id = $1', [uid]);

    res.json(await fetchFullProfile(uid));
  })
);

router.post(
  '/uploads/image',
  requireAuth,
  uploadImage.single('file'),
  asyncHandler(async (req, res) => {
    if (!req.file) throw new HttpError(400, 'File gambar tidak ditemukan.');
    const url = `/uploads/${req.file.filename}`;
    res.status(201).json({ url, filename: req.file.filename, size: req.file.size });
  })
);

export default router;
