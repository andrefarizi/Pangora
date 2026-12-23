import { Pool, QueryResult, QueryResultRow } from 'pg';
import { env } from '../config/env';

export const pool = new Pool({
  connectionString: env.DATABASE_URL,
  max: 15,
  idleTimeoutMillis: 30_000,
});

// Tanpa penangan ini, database yang dimulai ulang mematikan seluruh server.
// Koneksi yang rusak dibuang pool, lalu permintaan berikutnya membuat koneksi baru.
pool.on('error', (err) => {
  console.error('[db] koneksi terputus:', err.message);
});

export async function query<T extends QueryResultRow = any>(
  text: string,
  params?: unknown[]
): Promise<QueryResult<T>> {
  return pool.query<T>(text, params);
}

export async function closePool(): Promise<void> {
  await pool.end();
}
