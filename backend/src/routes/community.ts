import { Router } from 'express';
import { z } from 'zod';
import { query } from '../db/pool';
import { asyncHandler, HttpError } from '../middleware/errorHandler';
import { optionalAuth, requireAuth } from '../middleware/auth';
import { timeAgo } from '../utils/dates';

const router = Router();

router.get(
  '/recipes/:id/comments',
  optionalAuth,
  asyncHandler(async (req, res) => {
    const uid = req.user?.sub || null;
    const cmRes = await query(
      `SELECT c.*, u.full_name AS author_name, u.handle,
              EXISTS(SELECT 1 FROM comment_likes cl WHERE cl.comment_id = c.id AND cl.user_id = $2) AS is_liked
       FROM comments c
       JOIN users u ON u.id = c.user_id
       WHERE c.recipe_id::text = $1 AND c.is_hidden = FALSE
       ORDER BY c.created_at DESC`,
      [req.params.id, uid]
    );

    const byId = new Map<string, any>();
    const roots: any[] = [];
    for (const row of cmRes.rows) {
      byId.set(row.id, {
        id: row.id,
        authorName: row.author_name,
        handle: row.handle || '@user',
        initials: String(row.author_name).slice(0, 2).toUpperCase(),
        timeAgo: timeAgo(row.created_at),
        text: row.body,
        likes: Number(row.likes_count),
        isLiked: Boolean(row.is_liked),
        parentId: row.parent_comment_id,
        replies: [],
      });
    }
    for (const node of byId.values()) {
      if (node.parentId && byId.has(node.parentId)) {
        byId.get(node.parentId).replies.push(node);
      } else {
        roots.push(node);
      }
    }

    res.json({ comments: roots });
  })
);

router.post(
  '/comments',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        recipeId: z.string().uuid(),
        body: z.string().min(1).max(600),
        parentCommentId: z.string().uuid().optional().nullable(),
      })
      .parse(req.body);

    const author = await query<any>('SELECT full_name, handle FROM users WHERE id = $1', [req.user!.sub]);
    const inserted = await query(
      `INSERT INTO comments (recipe_id, user_id, parent_comment_id, body)
       VALUES ($1,$2,$3,$4) RETURNING *`,
      [body.recipeId, req.user!.sub, body.parentCommentId || null, body.body.trim()]
    );
    res.status(201).json({
      comment: {
        id: inserted.rows[0].id,
        authorName: author.rows[0].full_name,
        handle: author.rows[0].handle || '@user',
        initials: String(author.rows[0].full_name).slice(0, 2).toUpperCase(),
        timeAgo: 'Baru saja',
        text: inserted.rows[0].body,
        likes: 0,
        isLiked: false,
        replies: [],
      },
    });
  })
);

router.post(
  '/comments/:id/like',
  requireAuth,
  asyncHandler(async (req, res) => {
    const uid = req.user!.sub;
    const cid = req.params.id;
    const existing = await query('SELECT 1 FROM comment_likes WHERE comment_id = $1 AND user_id = $2', [cid, uid]);
    if (existing.rowCount && existing.rowCount > 0) {
      await query('DELETE FROM comment_likes WHERE comment_id = $1 AND user_id = $2', [cid, uid]);
      await query('UPDATE comments SET likes_count = GREATEST(0, likes_count - 1) WHERE id = $1', [cid]);
      res.json({ liked: false });
    } else {
      await query('INSERT INTO comment_likes (comment_id, user_id) VALUES ($1,$2)', [cid, uid]);
      await query('UPDATE comments SET likes_count = likes_count + 1 WHERE id = $1', [cid]);
      res.json({ liked: true });
    }
  })
);

router.post(
  '/recipes/:id/recooks',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        caption: z.string().max(500).default(''),
        rating: z.number().int().min(1).max(5).default(5),
        photoUrl: z.string({ required_error: 'Foto hasil masak wajib diunggah.' }).min(1),
      })
      .parse(req.body);
    const recipe = await query<any>('SELECT title, author_id FROM recipes WHERE id::text = $1', [req.params.id]);
    if (recipe.rowCount === 0) throw new HttpError(404, 'Resep tidak ditemukan.');

    const inserted = await query(
      `INSERT INTO recooks (recipe_id, user_id, caption, rating, photo_url)
       VALUES ($1,$2,$3,$4,$5) RETURNING *`,
      [req.params.id, req.user!.sub, body.caption, body.rating, body.photoUrl]
    );
    const { title, author_id: authorId } = recipe.rows[0];
    if (authorId !== req.user!.sub) {
      await query(
        `INSERT INTO notifications (user_id, group_label, type, title, body, is_unread, ref_id)
         SELECT $1,'Hari ini','recipe','Recook baru di resep ' || $2, u.full_name || ' mengirim hasil masakan dari resepmu.', true, $3
         FROM users u WHERE u.id = $4`,
        [authorId, title, req.params.id, req.user!.sub]
      );
    }
    res.status(201).json({ recook: inserted.rows[0] });
  })
);

router.get(
  '/creators/:id',
  optionalAuth,
  asyncHandler(async (req, res) => {
    const cRes = await query(
      `SELECT id, full_name, handle, bio, created_at,
              (SELECT COUNT(*)::int FROM recipes r WHERE r.author_id = users.id AND r.status='PUBLISHED') AS recipe_count,
              (SELECT COUNT(*)::int FROM user_follows f WHERE f.creator_id = users.id) AS follower_count,
              (SELECT COUNT(*)::int FROM recooks rc JOIN recipes r ON r.id = rc.recipe_id WHERE r.author_id = users.id AND rc.is_hidden = FALSE) AS recook_count
       FROM users WHERE id::text = $1 OR handle = $1 LIMIT 1`,
      [req.params.id]
    );
    if (cRes.rowCount === 0) throw new HttpError(404, 'Kreator tidak ditemukan.');
    const c = cRes.rows[0];
    let isFollowed = false;
    if (req.user) {
      const fRes = await query('SELECT 1 FROM user_follows WHERE follower_id = $1 AND creator_id = $2', [req.user.sub, c.id]);
      isFollowed = Boolean(fRes.rowCount && fRes.rowCount > 0);
    }
    res.json({
      creator: {
        id: c.id,
        name: c.full_name,
        handle: c.handle,
        initials: String(c.full_name).slice(0, 2).toUpperCase(),
        bio: c.bio,
        joinedYear: new Date(c.created_at).getFullYear().toString(),
        recipeCount: Number(c.recipe_count),
        followerCountLabel: String(c.follower_count),
        recookCount: Number(c.recook_count),
        isFollowed,
      },
    });
  })
);

router.post(
  '/users/:id/follow',
  requireAuth,
  asyncHandler(async (req, res) => {
    const followerId = req.user!.sub;
    const creatorId = req.params.id;
    if (creatorId === followerId) throw new HttpError(400, 'Kamu tidak bisa mengikuti akunmu sendiri.');
    const existing = await query('SELECT 1 FROM user_follows WHERE follower_id = $1 AND creator_id = $2', [followerId, creatorId]);
    if (existing.rowCount && existing.rowCount > 0) {
      await query('DELETE FROM user_follows WHERE follower_id = $1 AND creator_id = $2', [followerId, creatorId]);
      res.json({ following: false });
    } else {
      await query('INSERT INTO user_follows (follower_id, creator_id) VALUES ($1,$2)', [followerId, creatorId]);
      res.json({ following: true });
    }
  })
);

router.post(
  '/messages',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z.object({ recipientId: z.string().uuid(), body: z.string().min(1).max(1000) }).parse(req.body);
    const inserted = await query(
      'INSERT INTO direct_messages (sender_id, recipient_id, body) VALUES ($1,$2,$3) RETURNING *',
      [req.user!.sub, body.recipientId, body.body.trim()]
    );
    res.status(201).json({ message: inserted.rows[0] });
  })
);

router.post(
  '/reports',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        targetType: z.enum(['COMMENT', 'RECOOK', 'REVIEW']),
        targetId: z.string().min(1),
        targetPreview: z.string().default(''),
        reason: z.string().min(3).max(300),
      })
      .parse(req.body);

    const inserted = await query(
      `INSERT INTO moderation_reports (reporter_id, target_type, target_id, target_preview, reason, status)
       VALUES ($1,$2,$3,$4,$5,'PENDING') RETURNING *`,
      [req.user!.sub, body.targetType, body.targetId, body.targetPreview, body.reason]
    );
    res.status(201).json({ report: inserted.rows[0], message: 'Laporanmu telah dikirim ke tim moderator.' });
  })
);

router.get(
  '/collections',
  requireAuth,
  asyncHandler(async (req, res) => {
    const cols = await query(
      `SELECT c.*, ARRAY(SELECT ci.recipe_id::text FROM collection_items ci WHERE ci.collection_id = c.id) AS recipe_ids
       FROM collections c WHERE c.user_id = $1 ORDER BY c.created_at ASC`,
      [req.user!.sub]
    );
    res.json({
      collections: cols.rows.map((c: any) => ({
        id: c.id,
        name: c.name,
        colorHex: c.color_hex,
        drawableKey: c.drawable_key,
        recipeCount: c.recipe_ids.length,
        recipeIds: c.recipe_ids,
      })),
    });
  })
);

router.post(
  '/collections',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({ name: z.string().min(1).max(80), colorHex: z.string().default('#D6F2E9') })
      .parse(req.body);
    const inserted = await query(
      'INSERT INTO collections (user_id, name, color_hex) VALUES ($1,$2,$3) RETURNING *',
      [req.user!.sub, body.name, body.colorHex]
    );
    res.status(201).json({ collection: inserted.rows[0] });
  })
);

router.post(
  '/collections/:id/recipes',
  requireAuth,
  asyncHandler(async (req, res) => {
    const recipeId = z.string().uuid().parse(req.body?.recipeId);
    await query('INSERT INTO collection_items (collection_id, recipe_id) VALUES ($1,$2) ON CONFLICT DO NOTHING', [
      req.params.id,
      recipeId,
    ]);
    res.status(201).json({ message: 'Resep ditambahkan ke koleksi.' });
  })
);

router.delete(
  '/collections/:id/recipes/:recipeId',
  requireAuth,
  asyncHandler(async (req, res) => {
    await query('DELETE FROM collection_items WHERE collection_id = $1 AND recipe_id = $2', [
      req.params.id,
      req.params.recipeId,
    ]);
    res.json({ message: 'Resep dihapus dari koleksi.' });
  })
);

router.get(
  '/favorites',
  requireAuth,
  asyncHandler(async (req, res) => {
    const favs = await query('SELECT target_type, target_id FROM user_favorites WHERE user_id = $1', [req.user!.sub]);
    const menuIds = favs.rows.filter((f: any) => f.target_type === 'MENU').map((f: any) => f.target_id);
    const recipeIds = favs.rows.filter((f: any) => f.target_type === 'RECIPE').map((f: any) => f.target_id);
    const warungIds = favs.rows.filter((f: any) => f.target_type === 'WARUNG').map((f: any) => f.target_id);
    const follows = await query<any>('SELECT creator_id FROM user_follows WHERE follower_id = $1', [req.user!.sub]);
    res.json({ menuIds, recipeIds, warungIds, creatorIds: follows.rows.map((f) => f.creator_id) });
  })
);

router.post(
  '/favorites/toggle',
  requireAuth,
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        targetType: z.enum(['MENU', 'RECIPE', 'WARUNG']),
        targetId: z.string().min(1),
      })
      .parse(req.body);
    const uid = req.user!.sub;
    const existing = await query(
      'SELECT id FROM user_favorites WHERE user_id = $1 AND target_type = $2 AND target_id = $3',
      [uid, body.targetType, body.targetId]
    );
    if (existing.rowCount && existing.rowCount > 0) {
      await query('DELETE FROM user_favorites WHERE id = $1', [existing.rows[0].id]);
      if (body.targetType === 'RECIPE') {
        await query('UPDATE recipes SET saves_count = GREATEST(0, saves_count - 1) WHERE id::text = $1', [body.targetId]);
      }
      res.json({ isFavorite: false });
    } else {
      await query('INSERT INTO user_favorites (user_id, target_type, target_id) VALUES ($1,$2,$3)', [
        uid,
        body.targetType,
        body.targetId,
      ]);
      if (body.targetType === 'RECIPE') {
        await query('UPDATE recipes SET saves_count = saves_count + 1 WHERE id::text = $1', [body.targetId]);
      }
      res.json({ isFavorite: true });
    }
  })
);

export default router;
