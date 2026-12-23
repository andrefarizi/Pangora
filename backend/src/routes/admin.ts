import { Router } from 'express';
import { z } from 'zod';
import { query } from '../db/pool';
import { asyncHandler, HttpError } from '../middleware/errorHandler';
import { requireAuth, requireRoles } from '../middleware/auth';
import { getAppSettings, settingsSchema } from '../services/appSettings';
import { logAdminAudit } from '../utils/audit';
import { slugify } from '../utils/jwt';

const router = Router();

router.use(requireAuth, requireRoles('MODERATOR', 'DATA_ADMIN', 'SUPER_ADMIN'));

// Tiap peran hanya memegang modulnya sendiri. Super Admin boleh semuanya.
router.use(['/recipes', '/reports', '/users', '/banners', '/challenges', '/notifications', '/tickets'], requireRoles('MODERATOR', 'SUPER_ADMIN'));
router.use(['/warungs', '/warung-proposals', '/ingredients'], requireRoles('DATA_ADMIN', 'SUPER_ADMIN'));
router.use(['/settings', '/audit-logs'], requireRoles('SUPER_ADMIN'));

// A1 — Overview
router.get(
  '/overview',
  asyncHandler(async (req, res) => {
    const limits = await getAppSettings();
    const [uCnt, recRev, repPen, propPen, warCnt, tickOpen, recentAudit, pubCnt, ingCnt] = await Promise.all([
      query("SELECT COUNT(*)::int AS cnt FROM users WHERE role IN ('USER','CREATOR')"),
      query("SELECT COUNT(*)::int AS cnt FROM recipes WHERE status = 'IN_REVIEW'"),
      query("SELECT COUNT(*)::int AS cnt FROM moderation_reports WHERE status = 'PENDING'"),
      query("SELECT COUNT(*)::int AS cnt FROM warung_proposals WHERE status = 'PENDING'"),
      query('SELECT COUNT(*)::int AS cnt FROM warungs'),
      query("SELECT COUNT(*)::int AS cnt FROM support_tickets WHERE status = 'OPEN'"),
      query('SELECT * FROM admin_audit_logs ORDER BY created_at DESC LIMIT 8'),
      query("SELECT COUNT(*)::int AS cnt FROM recipes WHERE status = 'PUBLISHED'"),
      query('SELECT COUNT(*)::int AS cnt FROM ingredients'),
    ]);

    const [staleRes, overdueRes, activityRes] = await Promise.all([
      query('SELECT COUNT(*)::int AS cnt FROM warungs WHERE last_price_survey_at < NOW() - make_interval(days => $1)', [limits.stale_price_days]),
      query("SELECT COUNT(*)::int AS cnt FROM recipes WHERE status = 'IN_REVIEW' AND updated_at < NOW() - make_interval(hours => $1)", [limits.review_sla_hours]),
      query(
        `SELECT d::date::text AS date,
                (SELECT COUNT(*)::int FROM expense_logs e WHERE e.spent_date = d::date) AS expenses,
                (SELECT COUNT(*)::int FROM recipes r WHERE r.created_at::date = d::date) AS recipes
         FROM generate_series(CURRENT_DATE - 6, CURRENT_DATE, INTERVAL '1 day') AS d ORDER BY d`
      ),
    ]);

    res.json({
      kpis: {
        totalUsers: Number(uCnt.rows[0].cnt),
        publishedRecipes: Number(pubCnt.rows[0].cnt),
        pendingRecipes: Number(recRev.rows[0].cnt),
        pendingReports: Number(repPen.rows[0].cnt),
        pendingWarungProposals: Number(propPen.rows[0].cnt),
        totalWarungs: Number(warCnt.rows[0].cnt),
        overdueRecipes: Number(overdueRes.rows[0].cnt),
        stalePriceWarungs: Number(staleRes.rows[0].cnt),
        openTickets: Number(tickOpen.rows[0].cnt),
        totalIngredients: Number(ingCnt.rows[0].cnt),
      },
      limits: { reviewSlaHours: limits.review_sla_hours, stalePriceDays: limits.stale_price_days },
      weeklyActivity: activityRes.rows,
      recentAudit: req.user!.role === 'SUPER_ADMIN' ? recentAudit.rows : [],
    });
  })
);

// A2 — Recipes queue
router.get(
  '/recipes',
  asyncHandler(async (req, res) => {
    const status = String(req.query.status || '').trim().toUpperCase();
    const q = String(req.query.q || '').trim().toLowerCase();
    const params: unknown[] = [];
    const conds: string[] = [];

    if (status && ['DRAFT', 'IN_REVIEW', 'PUBLISHED', 'REJECTED'].includes(status)) {
      params.push(status);
      conds.push(`r.status = $${params.length}`);
    }
    if (q) {
      params.push(`%${q}%`);
      conds.push(`(LOWER(r.title) LIKE $${params.length} OR LOWER(u.full_name) LIKE $${params.length})`);
    }
    const where = conds.length > 0 ? `WHERE ${conds.join(' AND ')}` : '';
    const rRes = await query(
      `SELECT r.*, u.full_name AS author_name, u.email AS author_email
       FROM recipes r JOIN users u ON u.id = r.author_id
       ${where}
       ORDER BY CASE r.status WHEN 'IN_REVIEW' THEN 1 WHEN 'REJECTED' THEN 2 WHEN 'DRAFT' THEN 3 ELSE 4 END, r.updated_at DESC`,
      params
    );
    res.json({ recipes: rRes.rows });
  })
);

// A3 — Recipe review detail
router.get(
  '/recipes/:id',
  asyncHandler(async (req, res) => {
    const rRes = await query(
      `SELECT r.*, u.full_name AS author_name, u.email AS author_email, u.handle AS author_handle
       FROM recipes r JOIN users u ON u.id = r.author_id WHERE r.id = $1`,
      [req.params.id]
    );
    if (rRes.rowCount === 0) throw new HttpError(404, 'Resep tidak ditemukan.');
    const [ings, steps] = await Promise.all([
      query('SELECT * FROM recipe_ingredients WHERE recipe_id = $1 ORDER BY sort_order ASC', [req.params.id]),
      query('SELECT * FROM recipe_steps WHERE recipe_id = $1 ORDER BY step_number ASC', [req.params.id]),
    ]);
    res.json({ recipe: rRes.rows[0], ingredients: ings.rows, steps: steps.rows });
  })
);

router.patch(
  '/recipes/:id/review',
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        decision: z.enum(['APPROVE', 'REJECT']),
        rejectionReason: z.string().trim().max(400).optional(),
        estimatedCostPerServing: z.number().int().min(0).optional(),
        caloriesPerServing: z.number().int().min(0).optional(),
        proteinPerServing: z.number().min(0).optional(),
      })
      .parse(req.body);

    if (body.decision === 'REJECT' && !body.rejectionReason) {
      throw new HttpError(400, 'Tulis alasan penolakan supaya kreator tahu yang harus diperbaiki.');
    }
    const status = body.decision === 'APPROVE' ? 'PUBLISHED' : 'REJECTED';
    // Resep yang sudah terbit masih boleh ditarik, tetapi draf kreator tidak boleh disentuh.
    const reviewable = body.decision === 'APPROVE' ? ['IN_REVIEW'] : ['IN_REVIEW', 'PUBLISHED'];
    const updated = await query(
      `UPDATE recipes SET
         status = $1,
         rejection_reason = $2,
         estimated_cost_per_serving = COALESCE($3, estimated_cost_per_serving),
         calories_per_serving = COALESCE($4, calories_per_serving),
         protein_per_serving = COALESCE($5, protein_per_serving),
         updated_at = NOW()
       WHERE id = $6 AND status = ANY($7)
       RETURNING *`,
      [
        status,
        body.decision === 'REJECT' ? body.rejectionReason : null,
        body.estimatedCostPerServing ?? null,
        body.caloriesPerServing ?? null,
        body.proteinPerServing ?? null,
        req.params.id,
        reviewable,
      ]
    );
    if (updated.rowCount === 0) {
      const found = await query('SELECT 1 FROM recipes WHERE id = $1', [req.params.id]);
      if (found.rowCount === 0) throw new HttpError(404, 'Resep tidak ditemukan.');
      throw new HttpError(409, 'Resep ini tidak sedang menunggu tinjauan. Muat ulang halaman.');
    }
    const rec = updated.rows[0];

    await query(
      `INSERT INTO notifications (user_id, group_label, type, title, body, is_unread, ref_id)
       VALUES ($1,'Hari ini','recipe',$2,$3,true,$4)`,
      [
        rec.author_id,
        body.decision === 'APPROVE' ? `Resep "${rec.title}" disetujui!` : `Resep "${rec.title}" perlu revisi`,
        body.decision === 'APPROVE'
          ? 'Resepmu sekarang tampil di Feed Komunitas Pangora.'
          : body.rejectionReason,
        rec.id,
      ]
    );

    await logAdminAudit({
      adminId: req.user!.sub,
      adminName: req.user!.name,
      action: body.decision === 'APPROVE' ? 'APPROVE_RECIPE' : 'REJECT_RECIPE',
      entityType: 'RECIPE',
      entityId: rec.id,
      details: { title: rec.title, status, reason: body.rejectionReason || null },
    });

    res.json({ recipe: rec, message: body.decision === 'APPROVE' ? 'Resep diterbitkan.' : 'Resep ditolak.' });
  })
);

// A4 — Moderation Reports
async function hideReportedContent(targetType: string, targetId: string): Promise<number> {
  if (targetType === 'COMMENT') {
    const res = await query('UPDATE comments SET is_hidden = TRUE WHERE id::text = $1 AND NOT is_hidden', [targetId]);
    return res.rowCount || 0;
  }
  if (targetType === 'RECOOK') {
    const res = await query('UPDATE recooks SET is_hidden = TRUE WHERE id::text = $1 AND NOT is_hidden', [targetId]);
    return res.rowCount || 0;
  }
  const res = await query(
    'UPDATE reviews SET is_hidden = TRUE WHERE id::text = $1 AND NOT is_hidden RETURNING menu_id, rating',
    [targetId]
  );
  const review = res.rows[0];
  if (review?.menu_id) {
    // Nilai ulasan yang disembunyikan ikut dikeluarkan dari rata-rata menu.
    await query(
      `UPDATE warung_menus SET
         rating_avg = CASE WHEN review_count > 1 THEN GREATEST(0, LEAST(5, ROUND(((rating_avg * review_count - $1) / (review_count - 1))::numeric, 2))) ELSE 0 END,
         review_count = GREATEST(0, review_count - 1)
       WHERE id = $2`,
      [review.rating, review.menu_id]
    );
  }
  return res.rowCount || 0;
}

router.get(
  '/reports',
  asyncHandler(async (_req, res) => {
    const rRes = await query(
      `SELECT mr.*, u.full_name AS reporter_name
       FROM moderation_reports mr
       LEFT JOIN users u ON u.id = mr.reporter_id
       ORDER BY CASE mr.status WHEN 'PENDING' THEN 1 ELSE 2 END, mr.created_at DESC`
    );
    res.json({ reports: rRes.rows });
  })
);

router.patch(
  '/reports/:id',
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        status: z.enum(['RESOLVED', 'DISMISSED']),
        hideContent: z.boolean().default(false),
        resolutionNote: z.string().max(400).default(''),
      })
      .parse(req.body);

    const updated = await query(
      `UPDATE moderation_reports SET
         status = $1, resolution_note = $2, resolved_by = $3, resolved_at = NOW()
       WHERE id = $4 AND status = 'PENDING' RETURNING *`,
      [body.status, body.resolutionNote, req.user!.sub, req.params.id]
    );
    if (updated.rowCount === 0) throw new HttpError(409, 'Laporan ini tidak ditemukan atau sudah ditangani.');
    const rep = updated.rows[0];

    const hiddenCount = body.hideContent ? await hideReportedContent(rep.target_type, rep.target_id) : 0;

    await logAdminAudit({
      adminId: req.user!.sub,
      adminName: req.user!.name,
      action: `REPORT_${body.status}`,
      entityType: 'REPORT',
      entityId: rep.id,
      details: { targetType: rep.target_type, hidden: hiddenCount > 0, note: body.resolutionNote },
    });
    res.json({ report: rep, contentHidden: hiddenCount > 0 });
  })
);

// A5 — Users & Creators
router.get(
  '/users',
  asyncHandler(async (req, res) => {
    const q = String(req.query.q || '').trim().toLowerCase();
    const role = String(req.query.role || '').trim().toUpperCase();
    const params: unknown[] = [];
    const conds: string[] = [];
    if (q) {
      params.push(`%${q}%`);
      conds.push(`(LOWER(full_name) LIKE $${params.length} OR LOWER(email) LIKE $${params.length})`);
    }
    if (role && ['USER', 'CREATOR', 'MODERATOR', 'DATA_ADMIN', 'SUPER_ADMIN'].includes(role)) {
      params.push(role);
      conds.push(`role = $${params.length}`);
    }
    const where = conds.length > 0 ? `WHERE ${conds.join(' AND ')}` : '';
    const uRes = await query(
      `SELECT id, full_name, email, phone, handle, role, account_status, is_creator, streak_days, created_at,
              (SELECT COUNT(*)::int FROM recipes r WHERE r.author_id = users.id) AS recipe_count
       FROM users ${where} ORDER BY created_at DESC`,
      params
    );
    res.json({ users: uRes.rows });
  })
);

router.patch(
  '/users/:id/status',
  asyncHandler(async (req, res) => {
    const accountStatus = z.enum(['ACTIVE', 'WARNED', 'BLOCKED']).parse(req.body?.accountStatus);
    const target = await query('SELECT role FROM users WHERE id = $1', [req.params.id]);
    if (target.rowCount === 0) throw new HttpError(404, 'Pengguna tidak ditemukan.');
    if (req.params.id === req.user!.sub) throw new HttpError(400, 'Status akunmu sendiri tidak bisa diubah.');
    if (!['USER', 'CREATOR'].includes(target.rows[0].role) && req.user!.role !== 'SUPER_ADMIN') {
      throw new HttpError(403, 'Hanya Super Admin yang bisa mengubah status akun admin.');
    }
    const updated = await query(
      'UPDATE users SET account_status = $1, updated_at = NOW() WHERE id = $2 RETURNING id, full_name, email, role, account_status',
      [accountStatus, req.params.id]
    );
    if (accountStatus === 'BLOCKED') {
      await query('UPDATE refresh_tokens SET revoked_at = NOW() WHERE user_id = $1 AND revoked_at IS NULL', [req.params.id]);
    }
    if (accountStatus === 'WARNED') {
      await query(
        `INSERT INTO notifications (user_id, group_label, type, title, body, is_unread)
         VALUES ($1,'Hari ini','system','Akunmu mendapat peringatan','Moderator menemukan aktivitas yang melanggar panduan komunitas. Pelanggaran berikutnya bisa membuat akunmu diblokir.',true)`,
        [req.params.id]
      );
    }
    await logAdminAudit({
      adminId: req.user!.sub,
      adminName: req.user!.name,
      action: 'UPDATE_USER_STATUS',
      entityType: 'USER',
      entityId: req.params.id,
      details: { name: updated.rows[0].full_name, accountStatus },
    });
    res.json({ user: updated.rows[0] });
  })
);

router.patch(
  '/users/:id/role',
  requireRoles('SUPER_ADMIN'),
  asyncHandler(async (req, res) => {
    const role = z.enum(['USER', 'CREATOR', 'MODERATOR', 'DATA_ADMIN', 'SUPER_ADMIN']).parse(req.body?.role);
    const isCreator = role === 'CREATOR';
    if (req.params.id === req.user!.sub) throw new HttpError(400, 'Peran akunmu sendiri tidak bisa diubah.');
    const updated = await query(
      'UPDATE users SET role = $1, is_creator = (is_creator OR $2), updated_at = NOW() WHERE id = $3 RETURNING id, full_name, email, role, account_status',
      [role, isCreator, req.params.id]
    );
    if (updated.rowCount === 0) throw new HttpError(404, 'Pengguna tidak ditemukan.');
    await logAdminAudit({
      adminId: req.user!.sub,
      adminName: req.user!.name,
      action: 'UPDATE_USER_ROLE',
      entityType: 'USER',
      entityId: req.params.id,
      details: { name: updated.rows[0].full_name, role },
    });
    res.json({ user: updated.rows[0] });
  })
);

// A6 — Warungs & Proposals
router.get(
  '/warungs',
  asyncHandler(async (_req, res) => {
    const limits = await getAppSettings();
    const wRes = await query(
      `SELECT w.*,
              (SELECT COUNT(*)::int FROM warung_menus m WHERE m.warung_id = w.id) AS menu_count,
              EXTRACT(DAY FROM NOW() - w.last_price_survey_at)::int AS price_age_days
       FROM warungs w ORDER BY w.name ASC`
    );
    res.json({ warungs: wRes.rows, stalePriceDays: limits.stale_price_days });
  })
);

router.post(
  '/warungs',
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        name: z.string().min(2),
        address: z.string().min(4),
        areaTag: z.string().default('Sekitar USU'),
        description: z.string().default(''),
        categories: z.string().default('Nasi · Lauk'),
        priceRange: z.string().default('Rp10–15rb'),
        lowestPriceIdr: z.number().int().min(1000).default(10000),
        latitude: z.number().default(3.5621),
        longitude: z.number().default(98.6565),
        openTime: z.string().default('07.00'),
        closeTime: z.string().default('21.00'),
        acceptsQris: z.boolean().default(true),
        isHalal: z.boolean().default(true),
      })
      .parse(req.body);

    const inserted = await query(
      `INSERT INTO warungs (slug, name, address, description, area_tag, latitude, longitude, open_time, close_time, categories, price_range, lowest_price_idr, accepts_qris, is_halal, verification_status, last_price_survey_at)
       VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11,$12,$13,$14,'VERIFIED',NOW()) RETURNING *`,
      [slugify(body.name), body.name, body.address, body.description, body.areaTag, body.latitude, body.longitude, body.openTime, body.closeTime, body.categories, body.priceRange, body.lowestPriceIdr, body.acceptsQris, body.isHalal]
    );
    await logAdminAudit({
      adminId: req.user!.sub,
      adminName: req.user!.name,
      action: 'CREATE_WARUNG',
      entityType: 'WARUNG',
      entityId: inserted.rows[0].id,
      details: { name: body.name },
    });
    res.status(201).json({ warung: inserted.rows[0] });
  })
);

router.patch(
  '/warungs/:id',
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        name: z.string().trim().min(2).max(120).optional(),
        address: z.string().trim().min(4).max(300).optional(),
        lowestPriceIdr: z.number().int().min(500).max(1000000).optional(),
        isOpen: z.boolean().optional(),
        verificationStatus: z.enum(['PENDING', 'VERIFIED']).optional(),
        markSurveyed: z.boolean().optional(),
      })
      .parse(req.body);

    const updated = await query(
      `UPDATE warungs SET
         name = COALESCE($1, name),
         address = COALESCE($2, address),
         lowest_price_idr = COALESCE($3, lowest_price_idr),
         is_open = COALESCE($4, is_open),
         verification_status = COALESCE($5, verification_status),
         last_price_survey_at = CASE WHEN $6 = TRUE THEN NOW() ELSE last_price_survey_at END
       WHERE id = $7 RETURNING *`,
      [body.name ?? null, body.address ?? null, body.lowestPriceIdr ?? null, body.isOpen ?? null, body.verificationStatus ?? null, body.markSurveyed ?? false, req.params.id]
    );
    if (updated.rowCount === 0) throw new HttpError(404, 'Warung tidak ditemukan.');
    await logAdminAudit({
      adminId: req.user!.sub,
      adminName: req.user!.name,
      action: body.markSurveyed ? 'SURVEY_WARUNG' : 'UPDATE_WARUNG',
      entityType: 'WARUNG',
      entityId: req.params.id,
      details: { name: updated.rows[0].name, ...body },
    });
    res.json({ warung: updated.rows[0] });
  })
);

router.post(
  '/warungs/:id/menus',
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        name: z.string().min(2),
        priceIdr: z.number().int().min(1000),
        category: z.string().default('Hemat'),
        caloriesKcal: z.number().int().default(400),
        proteinG: z.number().default(18),
      })
      .parse(req.body);

    const warung = await query('SELECT name FROM warungs WHERE id = $1', [req.params.id]);
    if (warung.rowCount === 0) throw new HttpError(404, 'Warung tidak ditemukan.');
    const { hemat_threshold_idr: hematLimit } = await getAppSettings();
    const inserted = await query(
      `INSERT INTO warung_menus (slug, warung_id, name, price_idr, category, calories_kcal, protein_g, is_hemat, badge_label)
       VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9) RETURNING *`,
      [slugify(body.name), req.params.id, body.name, body.priceIdr, body.category, body.caloriesKcal, body.proteinG, body.priceIdr <= hematLimit, body.priceIdr <= hematLimit ? 'Hemat' : 'Sesuai budget']
    );
    await logAdminAudit({
      adminId: req.user!.sub,
      adminName: req.user!.name,
      action: 'CREATE_MENU',
      entityType: 'MENU',
      entityId: inserted.rows[0].id,
      details: { name: body.name, warungName: warung.rows[0].name, priceIdr: body.priceIdr },
    });
    res.status(201).json({ menu: inserted.rows[0] });
  })
);

router.get(
  '/warung-proposals',
  asyncHandler(async (_req, res) => {
    const pRes = await query(
      `SELECT wp.*, u.full_name AS submitter_name
       FROM warung_proposals wp
       LEFT JOIN users u ON u.id = wp.submitted_by
       ORDER BY CASE wp.status WHEN 'PENDING' THEN 1 ELSE 2 END, wp.created_at DESC`
    );
    res.json({ proposals: pRes.rows });
  })
);

router.patch(
  '/warung-proposals/:id',
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        status: z.enum(['APPROVED', 'REJECTED']),
        reviewNote: z.string().default(''),
      })
      .parse(req.body);

    const pRes = await query(
      "UPDATE warung_proposals SET status = $1, review_note = $2 WHERE id = $3 AND status = 'PENDING' RETURNING *",
      [body.status, body.reviewNote, req.params.id]
    );
    if (pRes.rowCount === 0) throw new HttpError(409, 'Usulan ini tidak ditemukan atau sudah ditinjau.');
    const prop = pRes.rows[0];

    if (body.status === 'APPROVED') {
      await query(
        `INSERT INTO warungs (slug, name, address, description, area_tag, latitude, longitude, categories, price_range, lowest_price_idr, verification_status, last_price_survey_at)
         VALUES ($1,$2,$3,$4,$5,$6,$7,'Usulan Komunitas',$8,$9,'VERIFIED',NOW())`,
        [slugify(prop.warung_name), prop.warung_name, prop.address, prop.menu_sample, prop.area_tag, prop.latitude, prop.longitude, `Rp${Math.round(prop.suggested_price_idr / 1000)}rb`, prop.suggested_price_idr]
      );
    }
    if (prop.submitted_by) {
      const approved = body.status === 'APPROVED';
      await query(
        `INSERT INTO notifications (user_id, group_label, type, title, body, is_unread)
         VALUES ($1,'Hari ini','system',$2,$3,true)`,
        [
          prop.submitted_by,
          approved ? `Usulan "${prop.warung_name}" diterima!` : `Usulan "${prop.warung_name}" belum bisa ditambahkan`,
          approved ? 'Terima kasih! Warungnya sekarang bisa ditemukan di peta Pangora.' : body.reviewNote || 'Datanya belum bisa kami pastikan.',
        ]
      );
    }
    await logAdminAudit({
      adminId: req.user!.sub,
      adminName: req.user!.name,
      action: `WARUNG_PROPOSAL_${body.status}`,
      entityType: 'WARUNG_PROPOSAL',
      entityId: prop.id,
      details: { warungName: prop.warung_name },
    });
    res.json({ proposal: prop });
  })
);

// A7 — Ingredients TKPI CRUD
router.get(
  '/ingredients',
  asyncHandler(async (_req, res) => {
    const result = await query('SELECT * FROM ingredients ORDER BY category ASC, name ASC');
    res.json({ ingredients: result.rows });
  })
);

const ingSchema = z.object({
  name: z.string().trim().min(2).max(80),
  category: z.enum(['SAYUR', 'LAUK', 'BUMBU', 'POKOK', 'BUAH']),
  defaultUnit: z.string().trim().min(1).max(30).default('100g'),
  avgPriceIdr: z.number().int().min(100).max(1000000),
  caloriesPer100g: z.number().int().min(0).max(900),
  proteinPer100g: z.number().min(0).max(100),
  carbsPer100g: z.number().min(0).max(100).default(0),
  fatPer100g: z.number().min(0).max(100).default(0),
  tkpiCode: z.string().trim().max(30).optional(),
});

async function assertIngredientNameFree(name: string, exceptId?: string) {
  const same = await query('SELECT 1 FROM ingredients WHERE LOWER(name) = LOWER($1) AND ($2::uuid IS NULL OR id <> $2)', [name, exceptId ?? null]);
  if (same.rowCount) throw new HttpError(409, `Bahan "${name}" sudah ada di daftar.`);
}

router.post(
  '/ingredients',
  asyncHandler(async (req, res) => {
    const body = ingSchema.parse(req.body);
    await assertIngredientNameFree(body.name);
    const inserted = await query(
      `INSERT INTO ingredients (name, category, default_unit, avg_price_idr, calories_per_100g, protein_per_100g, carbs_per_100g, fat_per_100g, tkpi_code)
       VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9) RETURNING *`,
      [body.name, body.category, body.defaultUnit, body.avgPriceIdr, body.caloriesPer100g, body.proteinPer100g, body.carbsPer100g, body.fatPer100g, body.tkpiCode || null]
    );
    await logAdminAudit({
      adminId: req.user!.sub,
      adminName: req.user!.name,
      action: 'CREATE_INGREDIENT',
      entityType: 'INGREDIENT',
      entityId: inserted.rows[0].id,
      details: { name: body.name },
    });
    res.status(201).json({ ingredient: inserted.rows[0] });
  })
);

router.patch(
  '/ingredients/:id',
  asyncHandler(async (req, res) => {
    // Nilai bawaan dilepas supaya kolom yang tidak dikirim tidak ikut tertimpa.
    const body = ingSchema
      .extend({
        defaultUnit: ingSchema.shape.defaultUnit.removeDefault(),
        carbsPer100g: ingSchema.shape.carbsPer100g.removeDefault(),
        fatPer100g: ingSchema.shape.fatPer100g.removeDefault(),
      })
      .partial()
      .parse(req.body);
    if (body.name) await assertIngredientNameFree(body.name, req.params.id);
    const updated = await query(
      `UPDATE ingredients SET
         name = COALESCE($1, name),
         category = COALESCE($2, category),
         default_unit = COALESCE($3, default_unit),
         avg_price_idr = COALESCE($4, avg_price_idr),
         calories_per_100g = COALESCE($5, calories_per_100g),
         protein_per_100g = COALESCE($6, protein_per_100g),
         carbs_per_100g = COALESCE($7, carbs_per_100g),
         fat_per_100g = COALESCE($8, fat_per_100g)
       WHERE id = $9 RETURNING *`,
      [body.name ?? null, body.category ?? null, body.defaultUnit ?? null, body.avgPriceIdr ?? null, body.caloriesPer100g ?? null, body.proteinPer100g ?? null, body.carbsPer100g ?? null, body.fatPer100g ?? null, req.params.id]
    );
    if (updated.rowCount === 0) throw new HttpError(404, 'Bahan tidak ditemukan.');
    await logAdminAudit({
      adminId: req.user!.sub,
      adminName: req.user!.name,
      action: 'UPDATE_INGREDIENT',
      entityType: 'INGREDIENT',
      entityId: req.params.id,
      details: { name: updated.rows[0].name, ...body },
    });
    res.json({ ingredient: updated.rows[0] });
  })
);

router.delete(
  '/ingredients/:id',
  asyncHandler(async (req, res) => {
    const removed = await query('DELETE FROM ingredients WHERE id = $1 RETURNING name', [req.params.id]);
    if (removed.rowCount === 0) throw new HttpError(404, 'Bahan tidak ditemukan.');
    await logAdminAudit({
      adminId: req.user!.sub,
      adminName: req.user!.name,
      action: 'DELETE_INGREDIENT',
      entityType: 'INGREDIENT',
      entityId: req.params.id,
      details: { name: removed.rows[0].name },
    });
    res.json({ message: 'Bahan dihapus.' });
  })
);

// A8 — Banners & Challenges
// Halaman aplikasi yang boleh dibuka dari banner Beranda.
const BANNER_ROUTES = ['user/recipes', 'user/search', 'user/scan_guide', 'user/achievements', 'user/budget_monitor', 'user/meal_plan', 'user/warung_map'] as const;

router.get('/banners', asyncHandler(async (_req, res) => {
  const bRes = await query('SELECT * FROM home_banners ORDER BY sort_order ASC, created_at DESC');
  res.json({ banners: bRes.rows });
}));

router.post('/banners', asyncHandler(async (req, res) => {
  const body = z.object({
    title: z.string().trim().min(2).max(60),
    subtitle: z.string().trim().max(120).default(''),
    ctaLabel: z.string().trim().min(2).max(20).default('Lihat'),
    targetRoute: z.enum(BANNER_ROUTES).default('user/recipes'),
    bgColorHex: z.string().regex(/^#[0-9A-Fa-f]{6}$/).default('#0A835D'),
    isActive: z.boolean().default(true),
  }).parse(req.body);
  const inserted = await query(
    `INSERT INTO home_banners (title, subtitle, cta_label, target_route, bg_color_hex, is_active)
     VALUES ($1,$2,$3,$4,$5,$6) RETURNING *`,
    [body.title, body.subtitle, body.ctaLabel, body.targetRoute, body.bgColorHex, body.isActive]
  );
  await logAdminAudit({
    adminId: req.user!.sub,
    adminName: req.user!.name,
    action: 'CREATE_BANNER',
    entityType: 'BANNER',
    entityId: inserted.rows[0].id,
    details: { title: body.title },
  });
  res.status(201).json({ banner: inserted.rows[0] });
}));

router.patch('/banners/:id', asyncHandler(async (req, res) => {
  const isActive = z.boolean().optional().parse(req.body?.isActive);
  const title = z.string().optional().parse(req.body?.title);
  const updated = await query(
    'UPDATE home_banners SET is_active = COALESCE($1, is_active), title = COALESCE($2, title) WHERE id = $3 RETURNING *',
    [isActive ?? null, title ?? null, req.params.id]
  );
  if (updated.rowCount === 0) throw new HttpError(404, 'Banner tidak ditemukan.');
  await logAdminAudit({
    adminId: req.user!.sub,
    adminName: req.user!.name,
    action: 'UPDATE_BANNER',
    entityType: 'BANNER',
    entityId: req.params.id,
    details: { title: updated.rows[0].title, isActive: updated.rows[0].is_active },
  });
  res.json({ banner: updated.rows[0] });
}));

router.delete('/banners/:id', asyncHandler(async (req, res) => {
  const removed = await query('DELETE FROM home_banners WHERE id = $1 RETURNING title', [req.params.id]);
  if (removed.rowCount === 0) throw new HttpError(404, 'Banner tidak ditemukan.');
  await logAdminAudit({
    adminId: req.user!.sub,
    adminName: req.user!.name,
    action: 'DELETE_BANNER',
    entityType: 'BANNER',
    entityId: req.params.id,
    details: { title: removed.rows[0].title },
  });
  res.json({ message: 'Banner dihapus.' });
}));

router.get('/challenges', asyncHandler(async (_req, res) => {
  const cRes = await query('SELECT * FROM weekly_challenges ORDER BY created_at DESC');
  res.json({ challenges: cRes.rows });
}));

// Aplikasi hanya menampilkan satu tantangan, jadi yang lain dimatikan saat satu diaktifkan.
async function deactivateOtherChallenges(id: string) {
  await query('UPDATE weekly_challenges SET is_active = FALSE WHERE is_active AND id <> $1', [id]);
}

router.post('/challenges', asyncHandler(async (req, res) => {
  const body = z.object({
    title: z.string().trim().min(3).max(80),
    description: z.string().trim().max(300).default(''),
    targetDays: z.number().int().min(1).max(30).default(7),
    budgetCapIdr: z.number().int().min(10000).max(10000000).default(150000),
    isActive: z.boolean().default(true),
  }).parse(req.body);
  const inserted = await query(
    `INSERT INTO weekly_challenges (title, description, target_days, budget_cap_idr, is_active)
     VALUES ($1,$2,$3,$4,$5) RETURNING *`,
    [body.title, body.description, body.targetDays, body.budgetCapIdr, body.isActive]
  );
  if (body.isActive) await deactivateOtherChallenges(inserted.rows[0].id);
  await logAdminAudit({
    adminId: req.user!.sub,
    adminName: req.user!.name,
    action: 'CREATE_CHALLENGE',
    entityType: 'CHALLENGE',
    entityId: inserted.rows[0].id,
    details: { title: body.title },
  });
  res.status(201).json({ challenge: inserted.rows[0] });
}));

router.patch('/challenges/:id', asyncHandler(async (req, res) => {
  const isActive = z.boolean().optional().parse(req.body?.isActive);
  const updated = await query(
    'UPDATE weekly_challenges SET is_active = COALESCE($1, is_active) WHERE id = $2 RETURNING *',
    [isActive ?? null, req.params.id]
  );
  if (updated.rowCount === 0) throw new HttpError(404, 'Tantangan tidak ditemukan.');
  if (isActive) await deactivateOtherChallenges(req.params.id);
  await logAdminAudit({
    adminId: req.user!.sub,
    adminName: req.user!.name,
    action: 'UPDATE_CHALLENGE',
    entityType: 'CHALLENGE',
    entityId: req.params.id,
    details: { title: updated.rows[0].title, isActive: updated.rows[0].is_active },
  });
  res.json({ challenge: updated.rows[0] });
}));

// A9 — Broadcasts & Tickets
router.get('/notifications/broadcasts', asyncHandler(async (_req, res) => {
  const bRes = await query('SELECT * FROM broadcast_notifications ORDER BY created_at DESC LIMIT 30');
  res.json({ broadcasts: bRes.rows });
}));

router.post('/notifications/broadcast', asyncHandler(async (req, res) => {
  const body = z.object({
    targetRole: z.enum(['ALL', 'USER', 'CREATOR']).default('ALL'),
    title: z.string().trim().min(2).max(120),
    body: z.string().trim().min(4).max(500),
  }).parse(req.body);

  const roles = body.targetRole === 'ALL' ? ['USER', 'CREATOR'] : [body.targetRole];
  const sent = await query(
    `INSERT INTO notifications (user_id, group_label, type, title, body, is_unread)
     SELECT id, 'Hari ini', 'system', $2, $3, true FROM users
     WHERE role = ANY($1) AND account_status <> 'BLOCKED'`,
    [roles, body.title, body.body]
  );

  const bc = await query(
    `INSERT INTO broadcast_notifications (sent_by, target_role, title, body, recipient_count)
     VALUES ($1,$2,$3,$4,$5) RETURNING *`,
    [req.user!.sub, body.targetRole, body.title, body.body, sent.rowCount || 0]
  );
  await logAdminAudit({
    adminId: req.user!.sub,
    adminName: req.user!.name,
    action: 'SEND_BROADCAST',
    entityType: 'BROADCAST',
    entityId: bc.rows[0].id,
    details: { title: body.title, targetRole: body.targetRole, recipients: sent.rowCount },
  });
  res.status(201).json({ broadcast: bc.rows[0], recipients: sent.rowCount });
}));

router.get('/tickets', asyncHandler(async (_req, res) => {
  const tRes = await query(
    `SELECT * FROM support_tickets ORDER BY CASE status WHEN 'OPEN' THEN 1 WHEN 'IN_PROGRESS' THEN 2 ELSE 3 END, created_at DESC`
  );
  res.json({ tickets: tRes.rows });
}));

router.patch('/tickets/:id', asyncHandler(async (req, res) => {
  const body = z.object({
    status: z.enum(['OPEN', 'IN_PROGRESS', 'RESOLVED']),
    adminReply: z.string().trim().max(1000).optional(),
  }).parse(req.body);
  if (body.status === 'RESOLVED' && !body.adminReply) {
    throw new HttpError(400, 'Tulis balasan untuk pengguna sebelum menyelesaikan tiket.');
  }
  const updated = await query(
    `UPDATE support_tickets SET status = $1, admin_reply = COALESCE($2, admin_reply), updated_at = NOW()
     WHERE id = $3 AND status <> 'RESOLVED' RETURNING *`,
    [body.status, body.adminReply || null, req.params.id]
  );
  if (updated.rowCount === 0) throw new HttpError(409, 'Tiket ini tidak ditemukan atau sudah selesai.');
  const ticket = updated.rows[0];
  if (body.adminReply && ticket.user_id) {
    await query(
      `INSERT INTO notifications (user_id, group_label, type, title, body, is_unread)
       VALUES ($1,'Hari ini','system',$2,$3,true)`,
      [ticket.user_id, `Balasan tiket: ${ticket.subject}`, body.adminReply]
    );
  }
  await logAdminAudit({
    adminId: req.user!.sub,
    adminName: req.user!.name,
    action: `TICKET_${body.status}`,
    entityType: 'TICKET',
    entityId: ticket.id,
    details: { subject: ticket.subject, reply: body.adminReply || null },
  });
  res.json({ ticket: updated.rows[0] });
}));

// A10 — Settings & Audit Logs
router.get('/settings', asyncHandler(async (_req, res) => {
  res.json({ settings: await getAppSettings() });
}));

router.put('/settings', asyncHandler(async (req, res) => {
  const body = settingsSchema.parse(req.body);
  const before = await getAppSettings();
  for (const [key, val] of Object.entries(body)) {
    await query(
      `INSERT INTO app_settings (key, value_json, updated_at)
       VALUES ($1,$2::jsonb,NOW())
       ON CONFLICT (key) DO UPDATE SET value_json = EXCLUDED.value_json, updated_at = NOW()`,
      [key, JSON.stringify(val)]
    );
  }
  const threshold = body.hemat_threshold_idr;
  if (threshold !== undefined && threshold !== before.hemat_threshold_idr) {
    await query(
      `UPDATE warung_menus SET
         is_hemat = price_idr <= $1,
         badge_label = CASE WHEN badge_label IN ('Hemat', 'Sesuai budget')
                            THEN CASE WHEN price_idr <= $1 THEN 'Hemat' ELSE 'Sesuai budget' END
                            ELSE badge_label END`,
      [threshold]
    );
  }
  await logAdminAudit({
    adminId: req.user!.sub,
    adminName: req.user!.name,
    action: 'UPDATE_SETTINGS',
    entityType: 'SETTINGS',
    details: body,
  });
  res.json({ settings: await getAppSettings(), message: 'Pengaturan aplikasi berhasil disimpan.' });
}));

router.get('/audit-logs', asyncHandler(async (req, res) => {
  const q = String(req.query.q || '').trim().toLowerCase();
  const aRes = q
    ? await query(
        'SELECT * FROM admin_audit_logs WHERE LOWER(action) LIKE $1 OR LOWER(admin_name) LIKE $1 OR LOWER(entity_type) LIKE $1 ORDER BY created_at DESC LIMIT 100',
        [`%${q}%`]
      )
    : await query('SELECT * FROM admin_audit_logs ORDER BY created_at DESC LIMIT 100');
  res.json({ logs: aRes.rows });
}));

export default router;
