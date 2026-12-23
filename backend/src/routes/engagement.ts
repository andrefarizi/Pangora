import { Router } from 'express';
import { z } from 'zod';
import { query } from '../db/pool';
import { asyncHandler } from '../middleware/errorHandler';
import { requireAuth } from '../middleware/auth';
import { getUserStats, syncBadges } from '../services/userStatsService';
import { dayGroup } from '../utils/dates';

const router = Router();

router.get(
  '/achievements',
  requireAuth,
  asyncHandler(async (req, res) => {
    const uid = req.user!.sub;
    const stats = await getUserStats(uid);
    const { streakDays } = stats;
    await syncBadges(uid, stats);
    const chRes = await query('SELECT * FROM weekly_challenges WHERE is_active = TRUE ORDER BY created_at DESC, target_days DESC LIMIT 1');
    const bRes = await query(
      `SELECT b.id, b.code, b.title, b.description, b.target_value, b.drawable_key,
              COALESCE(ub.unlocked, FALSE) AS unlocked,
              COALESCE(ub.progress_value, 0) AS progress_value
       FROM badges b
       LEFT JOIN user_badges ub ON ub.badge_id = b.id AND ub.user_id = $1
       ORDER BY unlocked DESC, b.title ASC`,
      [uid]
    );

    // Tujuh hari terakhir: tanggal yang punya catatan pengeluaran beserta totalnya.
    const weekRes = await query<any>(
      `SELECT spent_date::text AS date, SUM(amount_idr)::int AS total FROM expense_logs
       WHERE user_id = $1 AND spent_date > CURRENT_DATE - 7 AND spent_date <= CURRENT_DATE
       GROUP BY spent_date ORDER BY spent_date`,
      [uid]
    );
    const ch = chRes.rows[0] as any;

    res.json({
      streakDays,
      loggedDates: weekRes.rows.map((r) => r.date),
      activeChallenge: ch
        ? {
            id: ch.id,
            title: ch.title,
            description: ch.description,
            targetDays: Number(ch.target_days),
            budgetCapIdr: Number(ch.budget_cap_idr),
            daysDone: Math.min(Number(ch.target_days), weekRes.rows.length),
            spentIdr: weekRes.rows.reduce((sum, r) => sum + Number(r.total), 0),
          }
        : null,
      badges: bRes.rows.map((b: any) => ({
        id: b.id,
        code: b.code,
        title: b.title,
        description: b.description,
        unlocked: Boolean(b.unlocked),
        progressLabel: b.unlocked ? 'Terbuka' : b.code === 'JUARA_BUDGET'
            ? `Rp${Math.floor(Number(b.progress_value) / 1000)}rb / Rp${Math.floor(Number(b.target_value) / 1000)}rb`
            : `${b.progress_value} / ${b.target_value}`,
        drawableKey: b.drawable_key,
      })),
    });
  })
);

router.get(
  '/help/articles',
  asyncHandler(async (req, res) => {
    const q = String(req.query.q || '').trim().toLowerCase();
    const resDb = q
      ? await query(
          'SELECT * FROM help_articles WHERE LOWER(question) LIKE $1 OR LOWER(answer) LIKE $1 OR LOWER(topic) LIKE $1 ORDER BY sort_order ASC',
          [`%${q}%`]
        )
      : await query('SELECT * FROM help_articles ORDER BY sort_order ASC');
    res.json({ articles: resDb.rows });
  })
);

router.post(
  '/help/tickets',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        subject: z.string().min(3).max(160),
        message: z.string().min(5).max(1500),
      })
      .parse(req.body);
    const inserted = await query(
      'INSERT INTO support_tickets (user_id, user_email, subject, message) VALUES ($1,$2,$3,$4) RETURNING *',
      [req.user!.sub, req.user!.email, body.subject, body.message]
    );
    res.status(201).json({ ticket: inserted.rows[0], message: 'Tiket bantuanmu berhasil dikirim.' });
  })
);

router.get(
  '/notifications',
  requireAuth,
  asyncHandler(async (req, res) => {
    const nRes = await query(
      `SELECT id, group_label, type, title, body, is_unread, ref_id, created_at
       FROM notifications
       WHERE user_id = $1
       ORDER BY created_at DESC LIMIT 50`,
      [req.user!.sub]
    );
    res.json({
      notifications: nRes.rows.map((n: any) => ({
        id: n.id,
        group: dayGroup(n.created_at),
        type: n.type,
        title: n.title,
        body: n.body,
        timeLabel: new Date(n.created_at).toLocaleTimeString('id-ID', { hour: '2-digit', minute: '2-digit' }),
        isUnread: Boolean(n.is_unread),
        refId: n.ref_id,
      })),
    });
  })
);

router.patch(
  '/notifications/read-all',
  requireAuth,
  asyncHandler(async (req, res) => {
    await query('UPDATE notifications SET is_unread = FALSE WHERE user_id = $1', [req.user!.sub]);
    res.json({ message: 'Semua notifikasi ditandai dibaca.' });
  })
);

export default router;
