-- Aplikasi hanya memakai satu tantangan. Pertahankan yang selama ini tampil, matikan sisanya.
UPDATE weekly_challenges SET is_active = FALSE
WHERE is_active AND id <> (
  SELECT id FROM weekly_challenges WHERE is_active ORDER BY created_at DESC, target_days DESC LIMIT 1
);
