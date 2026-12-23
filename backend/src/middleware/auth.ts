import { NextFunction, Request, Response } from 'express';
import { query } from '../db/pool';
import { AccessTokenPayload, UserRole, verifyAccessToken } from '../utils/jwt';

declare global {
  namespace Express {
    interface Request {
      user?: AccessTokenPayload;
    }
  }
}

/**
 * Token hanya membuktikan siapa penggunanya. Status dan peran dibaca dari database supaya
 * akun yang diblokir atau diganti perannya langsung terdampak, tidak menunggu token kedaluwarsa.
 */
export async function requireAuth(req: Request, res: Response, next: NextFunction) {
  const header = req.headers.authorization;
  if (!header || !header.startsWith('Bearer ')) {
    res.status(401).json({ error: 'Token autentikasi diperlukan.' });
    return;
  }
  let payload: AccessTokenPayload;
  try {
    payload = verifyAccessToken(header.slice(7).trim());
  } catch {
    res.status(401).json({ error: 'Token tidak valid atau sudah kedaluwarsa.' });
    return;
  }
  try {
    const found = await query<{ role: UserRole; account_status: string }>(
      'SELECT role, account_status FROM users WHERE id = $1',
      [payload.sub]
    );
    const account = found.rows[0];
    if (!account) {
      res.status(401).json({ error: 'Akun tidak ditemukan. Silakan masuk lagi.' });
      return;
    }
    if (account.account_status === 'BLOCKED') {
      res.status(401).json({ error: 'Akun Anda sedang dinonaktifkan oleh moderator.' });
      return;
    }
    req.user = { ...payload, role: account.role };
    next();
  } catch (err) {
    next(err);
  }
}

export function optionalAuth(req: Request, _res: Response, next: NextFunction) {
  const header = req.headers.authorization;
  if (header && header.startsWith('Bearer ')) {
    try {
      req.user = verifyAccessToken(header.slice(7).trim());
    } catch {
      // ignore invalid optional token
    }
  }
  next();
}

export function requireRoles(...allowed: UserRole[]) {
  return (req: Request, res: Response, next: NextFunction) => {
    if (!req.user) {
      res.status(401).json({ error: 'Token autentikasi diperlukan.' });
      return;
    }
    if (!allowed.includes(req.user.role)) {
      res.status(403).json({ error: 'Akses ditolak untuk peran akun Anda.' });
      return;
    }
    next();
  };
}
