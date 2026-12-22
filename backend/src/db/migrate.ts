import fs from 'fs';
import path from 'path';
import { closePool, pool } from './pool';

async function migrate() {
  const sqlDir = path.resolve(__dirname, '../../sql');
  const files = fs
    .readdirSync(sqlDir)
    .filter((f) => f.endsWith('.sql'))
    .sort();

  const client = await pool.connect();
  try {
    await client.query(`
      CREATE TABLE IF NOT EXISTS schema_migrations (
        version TEXT PRIMARY KEY,
        applied_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
      );
    `);

    for (const file of files) {
      const existing = await client.query(
        'SELECT version FROM schema_migrations WHERE version = $1',
        [file]
      );
      if (existing.rowCount && existing.rowCount > 0) {
        console.log(`[migrate] skip ${file} (already applied)`);
        continue;
      }

      const sql = fs.readFileSync(path.join(sqlDir, file), 'utf8');
      await client.query('BEGIN');
      try {
        await client.query(sql);
        await client.query('INSERT INTO schema_migrations (version) VALUES ($1)', [file]);
        await client.query('COMMIT');
        console.log(`[migrate] applied ${file}`);
      } catch (err) {
        await client.query('ROLLBACK');
        throw err;
      }
    }
    console.log('[migrate] done.');
  } finally {
    client.release();
    await closePool();
  }
}

migrate().catch((err) => {
  console.error('[migrate] failed:', err);
  process.exit(1);
});
