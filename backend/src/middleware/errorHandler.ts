import { NextFunction, Request, Response } from 'express';
import { z, ZodError, ZodIssueCode } from 'zod';

// Pesan bawaan zod berbahasa Inggris, padahal tampil langsung ke pengguna.
z.setErrorMap((issue, ctx) => {
  switch (issue.code) {
    case ZodIssueCode.invalid_type:
      return { message: issue.received === 'undefined' ? 'wajib diisi' : 'isian tidak sesuai' };
    case ZodIssueCode.too_small:
      if (issue.type === 'string') return { message: Number(issue.minimum) <= 1 ? 'wajib diisi' : `minimal ${issue.minimum} karakter` };
      return { message: `minimal ${issue.minimum}` };
    case ZodIssueCode.too_big:
      return { message: issue.type === 'string' ? `maksimal ${issue.maximum} karakter` : `maksimal ${issue.maximum}` };
    case ZodIssueCode.invalid_string:
      return { message: 'formatnya tidak valid' };
    case ZodIssueCode.invalid_enum_value:
      return { message: 'pilihan tidak dikenal' };
    default:
      return { message: ctx.defaultError };
  }
});

export class HttpError extends Error {
  status: number;
  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

export function asyncHandler(
  fn: (req: Request, res: Response, next: NextFunction) => Promise<any>
) {
  return (req: Request, res: Response, next: NextFunction) => {
    Promise.resolve(fn(req, res, next)).catch(next);
  };
}

export function errorHandler(err: any, _req: Request, res: Response, _next: NextFunction) {
  if (err instanceof ZodError) {
    res.status(400).json({
      error: 'Validasi input gagal.',
      details: err.errors.map((e) => ({ path: e.path.join('.'), message: e.message })),
    });
    return;
  }
  if (err instanceof HttpError) {
    res.status(err.status).json({ error: err.message });
    return;
  }
  if (err?.code === '23505') {
    res.status(409).json({ error: 'Data sudah terdaftar.' });
    return;
  }
  if (err?.code === '22P02') {
    res.status(400).json({ error: 'Format ID atau parameter tidak valid.' });
    return;
  }
  console.error('[error]', err);
  res.status(500).json({ error: 'Terjadi kesalahan pada server.' });
}
