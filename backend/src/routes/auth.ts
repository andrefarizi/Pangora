import { Router } from 'express';
import bcrypt from 'bcryptjs';
import { z } from 'zod';
import { env } from '../config/env';
import { query } from '../db/pool';
import { asyncHandler, HttpError } from '../middleware/errorHandler';
import { requireAuth } from '../middleware/auth';
import {
  generateOtpCode,
  sha256,
  signAccessToken,
  signRefreshToken,
  verifyRefreshToken,
  UserRole,
} from '../utils/jwt';

const router = Router();

const registerSchema = z.object({
  fullName: z.string().min(2).max(100),
  email: z.string().email(),
  password: z.string().min(8).max(128),
});

const MAX_CODE_ATTEMPTS = 5;
const CODE_LOCK_MS = 15 * 60 * 1000;
const failedCodes = new Map<string, { count: number; until: number }>();

/** Kode hanya 4 digit, jadi percobaan salah dibatasi supaya tidak bisa ditebak. */
function assertCodeAttemptsLeft(email: string) {
  const entry = failedCodes.get(email);
  if (!entry) return;
  if (entry.until < Date.now()) {
    failedCodes.delete(email);
  } else if (entry.count >= MAX_CODE_ATTEMPTS) {
    throw new HttpError(429, 'Terlalu banyak percobaan. Coba lagi dalam 15 menit.');
  }
}

function registerFailedCode(email: string) {
  const count = (failedCodes.get(email)?.count ?? 0) + 1;
  failedCodes.set(email, { count, until: Date.now() + CODE_LOCK_MS });
}

const verifyOtpSchema = z.object({
  email: z.string().email(),
  code: z.string().min(4).max(6),
});

const loginSchema = z.object({
  email: z.string().email(),
  password: z.string().min(1),
});

const googleSchema = z.object({
  email: z.string().email(),
  fullName: z.string().min(1).default('Pengguna Google'),
  idToken: z.string().optional(),
});

async function issueTokens(user: { id: string; email: string; role: UserRole; full_name: string }) {
  const payload = { sub: user.id, email: user.email, role: user.role, name: user.full_name };
  const accessToken = signAccessToken(payload);
  const refreshToken = signRefreshToken(payload);
  const expiresAt = new Date(Date.now() + 30 * 24 * 60 * 60 * 1000).toISOString();
  await query(
    'INSERT INTO refresh_tokens (user_id, token_hash, expires_at) VALUES ($1,$2,$3)',
    [user.id, sha256(refreshToken), expiresAt]
  );
  return { accessToken, refreshToken };
}

async function createOtp(email: string, purpose: string = 'VERIFY_EMAIL'): Promise<string> {
  const code = generateOtpCode(env.OTP_LENGTH);
  const expiresAt = new Date(Date.now() + env.OTP_EXPIRES_MINUTES * 60 * 1000).toISOString();
  await query(
    'INSERT INTO otp_codes (email, code_hash, purpose, expires_at) VALUES ($1,$2,$3,$4)',
    [email.toLowerCase(), sha256(code), purpose, expiresAt]
  );
  if (env.NODE_ENV !== 'production') {
    console.log(`[OTP][${purpose}] ${email} -> ${code}`);
  }
  return code;
}

function serializeUser(u: any) {
  return {
    id: u.id,
    fullName: u.full_name,
    email: u.email,
    phone: u.phone || '',
    handle: u.handle || '',
    bio: u.bio || '',
    avatarUrl: u.avatar_url || null,
    role: u.role,
    accountStatus: u.account_status,
    isCreator: Boolean(u.is_creator),
    onboardingCompleted: Boolean(u.onboarding_completed),
    streakDays: Number(u.streak_days || 0),
    emailVerified: Boolean(u.email_verified),
  };
}

router.post(
  '/register',
  asyncHandler(async (req, res) => {
    const body = registerSchema.parse(req.body);
    const email = body.email.toLowerCase().trim();
    const existing = await query('SELECT id FROM users WHERE email = $1', [email]);
    if (existing.rowCount && existing.rowCount > 0) {
      throw new HttpError(409, 'Email sudah terdaftar. Silakan masuk.');
    }
    const passwordHash = await bcrypt.hash(body.password, 10);
    const handle = '@' + email.split('@')[0].replace(/[^a-z0-9_]/gi, '').slice(0, 18);

    const userRes = await query(
      `INSERT INTO users (full_name, email, password_hash, handle, role, is_creator, email_verified)
       VALUES ($1,$2,$3,$4,'USER',false,false)
       RETURNING *`,
      [body.fullName.trim(), email, passwordHash, handle]
    );
    const user = userRes.rows[0];

    await query(
      `INSERT INTO user_preferences (user_id) VALUES ($1) ON CONFLICT DO NOTHING`,
      [user.id]
    );
    await query(
      `INSERT INTO budget_configs (user_id) VALUES ($1) ON CONFLICT DO NOTHING`,
      [user.id]
    );
    await query(
      `INSERT INTO user_locations (user_id, label, address_detail, area_tag, latitude, longitude, is_active)
       VALUES ($1,'Kos sekitar Kampus USU','Jl. Melati No. 14 · Medan','Pintu 1 USU',3.5621,98.6565,true)`,
      [user.id]
    );

    const otp = await createOtp(email, 'VERIFY_EMAIL');
    res.status(201).json({
      message: 'Akun berhasil dibuat. Silakan masukkan kode verifikasi.',
      user: serializeUser(user),
      otpLength: env.OTP_LENGTH,
      ...(env.NODE_ENV !== 'production' ? { devOtp: otp } : {}),
    });
  })
);

router.post(
  '/verify-otp',
  asyncHandler(async (req, res) => {
    const body = verifyOtpSchema.parse(req.body);
    const email = body.email.toLowerCase().trim();
    assertCodeAttemptsLeft(email);
    const codeHash = sha256(body.code.trim());

    const otpRes = await query(
      `SELECT id FROM otp_codes
       WHERE email = $1 AND code_hash = $2 AND purpose = 'VERIFY_EMAIL' AND consumed_at IS NULL AND expires_at > NOW()
       ORDER BY created_at DESC LIMIT 1`,
      [email, codeHash]
    );
    if (otpRes.rowCount === 0) {
      registerFailedCode(email);
      throw new HttpError(400, 'Kode OTP tidak valid atau sudah kedaluwarsa.');
    }

    await query('UPDATE otp_codes SET consumed_at = NOW() WHERE id = $1', [otpRes.rows[0].id]);
    const userRes = await query(
      `UPDATE users SET email_verified = TRUE, updated_at = NOW() WHERE email = $1 RETURNING *`,
      [email]
    );
    if (userRes.rowCount === 0) {
      throw new HttpError(404, 'Akun tidak ditemukan.');
    }
    const user = userRes.rows[0];
    const tokens = await issueTokens(user);
    res.json({
      message: 'Email berhasil diverifikasi.',
      user: serializeUser(user),
      ...tokens,
    });
  })
);

router.post(
  '/resend-otp',
  asyncHandler(async (req, res) => {
    const email = z.string().email().parse(req.body?.email).toLowerCase().trim();
    const otp = await createOtp(email, 'VERIFY_EMAIL');
    res.json({
      message: 'Kode verifikasi baru telah dikirim.',
      otpLength: env.OTP_LENGTH,
      ...(env.NODE_ENV !== 'production' ? { devOtp: otp } : {}),
    });
  })
);

router.post(
  '/login',
  asyncHandler(async (req, res) => {
    const body = loginSchema.parse(req.body);
    const email = body.email.toLowerCase().trim();
    const userRes = await query('SELECT * FROM users WHERE email = $1', [email]);
    if (userRes.rowCount === 0) {
      throw new HttpError(401, 'Email atau kata sandi salah.');
    }
    const user = userRes.rows[0];
    if (user.account_status === 'BLOCKED') {
      throw new HttpError(403, 'Akun Anda sedang dinonaktifkan oleh moderator.');
    }
    const ok = await bcrypt.compare(body.password, user.password_hash);
    if (!ok) {
      throw new HttpError(401, 'Email atau kata sandi salah.');
    }
    const tokens = await issueTokens(user);
    res.json({
      message: 'Berhasil masuk.',
      user: serializeUser(user),
      ...tokens,
    });
  })
);

router.post(
  '/google',
  asyncHandler(async (req, res) => {
    const body = googleSchema.parse(req.body);
    const email = body.email.toLowerCase().trim();
    let userRes = await query('SELECT * FROM users WHERE email = $1', [email]);
    if (userRes.rowCount === 0) {
      const dummyHash = await bcrypt.hash(`google_${Date.now()}_${Math.random()}`, 10);
      const handle = '@' + email.split('@')[0].slice(0, 18);
      userRes = await query(
        `INSERT INTO users (full_name, email, password_hash, handle, role, email_verified)
         VALUES ($1,$2,$3,$4,'USER',true) RETURNING *`,
        [body.fullName, email, dummyHash, handle]
      );
      await query('INSERT INTO user_preferences (user_id) VALUES ($1) ON CONFLICT DO NOTHING', [userRes.rows[0].id]);
      await query('INSERT INTO budget_configs (user_id) VALUES ($1) ON CONFLICT DO NOTHING', [userRes.rows[0].id]);
    }
    const user = userRes.rows[0];
    const tokens = await issueTokens(user);
    res.json({ user: serializeUser(user), ...tokens });
  })
);

router.post(
  '/forgot-password',
  asyncHandler(async (req, res) => {
    const email = z.string().email().parse(req.body?.email).toLowerCase().trim();
    const userRes = await query('SELECT 1 FROM users WHERE email = $1', [email]);
    const otp = userRes.rowCount ? await createOtp(email, 'RESET_PASSWORD') : null;
    res.json({
      message: 'Jika email terdaftar, kode reset kata sandi telah dikirim.',
      ...(otp && env.NODE_ENV !== 'production' ? { devOtp: otp } : {}),
    });
  })
);

router.post(
  '/reset-password',
  asyncHandler(async (req, res) => {
    const body = z
      .object({
        email: z.string().email(),
        code: z.string().min(4).max(6),
        newPassword: z.string().min(8).max(128),
      })
      .parse(req.body);
    const email = body.email.toLowerCase().trim();
    assertCodeAttemptsLeft(email);

    const otpRes = await query<{ id: string }>(
      `UPDATE otp_codes SET consumed_at = NOW()
       WHERE id = (
         SELECT id FROM otp_codes
         WHERE email = $1 AND code_hash = $2 AND purpose = 'RESET_PASSWORD' AND consumed_at IS NULL AND expires_at > NOW()
         ORDER BY created_at DESC LIMIT 1
       )
       RETURNING id`,
      [email, sha256(body.code.trim())]
    );
    if (otpRes.rowCount === 0) {
      registerFailedCode(email);
      throw new HttpError(400, 'Kode reset tidak valid atau sudah kedaluwarsa.');
    }
    failedCodes.delete(email);

    const passwordHash = await bcrypt.hash(body.newPassword, 10);
    const updated = await query<{ id: string }>(
      'UPDATE users SET password_hash = $1, updated_at = NOW() WHERE email = $2 RETURNING id',
      [passwordHash, email]
    );
    if (updated.rowCount === 0) throw new HttpError(404, 'Akun tidak ditemukan.');
    // Sesi lama dicabut supaya pemegang kata sandi lama tidak tetap masuk.
    await query('UPDATE refresh_tokens SET revoked_at = NOW() WHERE user_id = $1 AND revoked_at IS NULL', [updated.rows[0].id]);
    res.json({ message: 'Kata sandi berhasil diganti. Silakan masuk.' });
  })
);

router.post(
  '/refresh',
  asyncHandler(async (req, res) => {
    const refreshToken = z.string().min(10).parse(req.body?.refreshToken);
    let payload;
    try {
      payload = verifyRefreshToken(refreshToken);
    } catch {
      throw new HttpError(401, 'Refresh token tidak valid atau sudah kedaluwarsa.');
    }
    const hash = sha256(refreshToken);
    const dbRes = await query(
      `SELECT id, user_id FROM refresh_tokens WHERE token_hash = $1 AND revoked_at IS NULL AND expires_at > NOW()`,
      [hash]
    );
    if (dbRes.rowCount === 0) {
      throw new HttpError(401, 'Sesi tidak ditemukan atau sudah dicabut.');
    }
    const userRes = await query('SELECT * FROM users WHERE id = $1', [payload.sub]);
    if (userRes.rowCount === 0) {
      throw new HttpError(401, 'Pengguna tidak ditemukan.');
    }
    await query('UPDATE refresh_tokens SET revoked_at = NOW() WHERE id = $1', [dbRes.rows[0].id]);
    const tokens = await issueTokens(userRes.rows[0]);
    res.json(tokens);
  })
);

router.post(
  '/logout',
  requireAuth,
  asyncHandler(async (req, res) => {
    const refreshToken = req.body?.refreshToken;
    if (typeof refreshToken === 'string' && refreshToken.length > 0) {
      await query('UPDATE refresh_tokens SET revoked_at = NOW() WHERE token_hash = $1', [sha256(refreshToken)]);
    } else {
      await query('UPDATE refresh_tokens SET revoked_at = NOW() WHERE user_id = $1 AND revoked_at IS NULL', [req.user!.sub]);
    }
    res.json({ message: 'Berhasil keluar.' });
  })
);

export default router;
