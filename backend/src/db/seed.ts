import bcrypt from 'bcryptjs';
import { closePool, pool } from './pool';

const IDS = {
  // Users
  raka: '00000000-0000-4000-8000-000000000001',
  rina: '00000000-0000-4000-8000-000000000002',
  dimas: '00000000-0000-4000-8000-000000000003',
  yanti: '00000000-0000-4000-8000-000000000004',
  anakkos: '00000000-0000-4000-8000-000000000005',
  fajar: '00000000-0000-4000-8000-000000000006',
  nadia: '00000000-0000-4000-8000-000000000007',
  admin: '00000000-0000-4000-8000-000000000090',
  moderator: '00000000-0000-4000-8000-000000000091',
  dataAdmin: '00000000-0000-4000-8000-000000000092',
  // Warungs (10 warungs around USU Medan)
  w1: '00000000-0000-4000-8100-000000000001',
  w2: '00000000-0000-4000-8100-000000000002',
  w3: '00000000-0000-4000-8100-000000000003',
  w4: '00000000-0000-4000-8100-000000000004',
  w5: '00000000-0000-4000-8100-000000000005',
  w6: '00000000-0000-4000-8100-000000000006',
  w7: '00000000-0000-4000-8100-000000000007',
  w8: '00000000-0000-4000-8100-000000000008',
  w9: '00000000-0000-4000-8100-000000000009',
  w10: '00000000-0000-4000-8100-000000000010',
  // Recipes
  r1: '00000000-0000-4000-8200-000000000001',
  r2: '00000000-0000-4000-8200-000000000002',
  r3: '00000000-0000-4000-8200-000000000003',
  r4: '00000000-0000-4000-8200-000000000004',
  r5: '00000000-0000-4000-8200-000000000005',
  r6: '00000000-0000-4000-8200-000000000006', // IN_REVIEW
  r7: '00000000-0000-4000-8200-000000000007', // IN_REVIEW
  // Menus
  m1: '00000000-0000-4000-8300-000000000001',
  m2: '00000000-0000-4000-8300-000000000002',
  m3: '00000000-0000-4000-8300-000000000003',
  m4: '00000000-0000-4000-8300-000000000004',
  m5: '00000000-0000-4000-8300-000000000005',
  m6: '00000000-0000-4000-8300-000000000006',
  m7: '00000000-0000-4000-8300-000000000007',
  m8: '00000000-0000-4000-8300-000000000008',
  m9: '00000000-0000-4000-8300-000000000009',
  m10: '00000000-0000-4000-8300-000000000010',
  m11: '00000000-0000-4000-8300-000000000011',
  m12: '00000000-0000-4000-8300-000000000012',
  m13: '00000000-0000-4000-8300-000000000013',
  m14: '00000000-0000-4000-8300-000000000014',
  m15: '00000000-0000-4000-8300-000000000015',
  // Collections
  col1: '00000000-0000-4000-8400-000000000001',
  col2: '00000000-0000-4000-8400-000000000002',
  col3: '00000000-0000-4000-8400-000000000003',
  col4: '00000000-0000-4000-8400-000000000004',
  // Meal Plan
  plan1: '00000000-0000-4000-8500-000000000001',
  // Locations
  loc1: '00000000-0000-4000-8600-000000000001',
  loc2: '00000000-0000-4000-8600-000000000002',
  loc3: '00000000-0000-4000-8600-000000000003',
  // Comments
  cm1: '00000000-0000-4000-8700-000000000001',
  cm1r: '00000000-0000-4000-8700-000000000002',
  cm2: '00000000-0000-4000-8700-000000000003',
  cm3: '00000000-0000-4000-8700-000000000004',
};

async function seed() {
  const client = await pool.connect();
  try {
    await client.query('BEGIN');

    const userPass = await bcrypt.hash('pangora123', 10);
    const adminPass = await bcrypt.hash('admin123', 10);
    const modPass = await bcrypt.hash('mod123', 10);
    const dataPass = await bcrypt.hash('data123', 10);

    // 1. Users
    const users = [
      [IDS.raka, 'Raka Pratama', 'raka@email.com', userPass, '0812-3456-7890', '@raka', 'Anak kos USU yang hobi masak hemat & sehat.', 'CREATOR', 'ACTIVE', true, true, 9],
      [IDS.rina, 'Dapur Mbak Rina', 'rina@pangora.id', userPass, '0812-1000-0001', '@mbakrina', 'Masak rumahan hemat untuk anak kos dan keluarga kecil. Semua resep di bawah Rp10.000 per porsi.', 'CREATOR', 'ACTIVE', true, true, 14],
      [IDS.dimas, 'Dapur Kos Dimas', 'dimas@pangora.id', userPass, '0812-1000-0002', '@kosdimas', 'Resep kilat 15 menit modal rice cooker & teflon untuk mahasiswa.', 'CREATOR', 'ACTIVE', true, true, 7],
      [IDS.yanti, 'Bu Yanti', 'yanti@pangora.id', userPass, '0812-1000-0003', '@buyanti', 'Menu sehat keluarga hemat dan bergizi seimbang setiap minggu.', 'CREATOR', 'ACTIVE', true, true, 21],
      [IDS.anakkos, 'Anak Kos ID', 'anakkos@pangora.id', userPass, '0812-1000-0004', '@anakkosid', 'Tips survival akhir bulan, meal prep mingguan, dan ide lauk irit.', 'CREATOR', 'ACTIVE', true, true, 5],
      [IDS.fajar, 'Fajar R.', 'fajar@email.com', userPass, '0813-2222-3333', '@fajar_r', 'Mahasiswa Teknik USU.', 'USER', 'ACTIVE', false, true, 3],
      [IDS.nadia, 'Nadia K.', 'nadia@email.com', userPass, '0813-4444-5555', '@nadiak', 'Suka recook menu murah.', 'USER', 'ACTIVE', false, true, 6],
      [IDS.admin, 'Super Admin Pangora', 'admin@pangora.id', adminPass, '0811-0000-0001', '@pangora_admin', 'Pengelola utama platform Pangora.', 'SUPER_ADMIN', 'ACTIVE', false, true, 0],
      [IDS.moderator, 'Moderator Konten', 'mod@pangora.id', modPass, '0811-0000-0002', '@pangora_mod', 'Tim moderasi resep & komunitas.', 'MODERATOR', 'ACTIVE', false, true, 0],
      [IDS.dataAdmin, 'Admin Data & Gizi', 'data@pangora.id', dataPass, '0811-0000-0003', '@pangora_data', 'Tim survei harga warung & data TKPI.', 'DATA_ADMIN', 'ACTIVE', false, true, 0],
    ] as const;

    for (const u of users) {
      await client.query(
        `INSERT INTO users (id, full_name, email, password_hash, phone, handle, bio, role, account_status, is_creator, onboarding_completed, streak_days, email_verified)
         VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11,$12,true)
         ON CONFLICT (email) DO UPDATE SET
           full_name = EXCLUDED.full_name,
           role = EXCLUDED.role,
           is_creator = EXCLUDED.is_creator`,
        [...u]
      );
    }

    // 2. Preferences & Budget for Raka
    const defaultReminders = JSON.stringify([
      { id: 'rm1', title: 'Sarapan', subtitle: 'Pengingat menu pagi', time: '06.30', enabled: true },
      { id: 'rm2', title: 'Makan siang', subtitle: 'Cek sisa budget siang', time: '12.00', enabled: true },
      { id: 'rm3', title: 'Makan malam', subtitle: 'Ide masak atau warung hemat', time: '18.30', enabled: true },
      { id: 'rm4', title: 'Catat pengeluaran', subtitle: 'Rekap harian sebelum tidur', time: '20.30', enabled: false },
    ]);

    await client.query(
      `INSERT INTO user_preferences (user_id, profile_type, living_place, restrictions, allergies, spice_level, reminders_master_enabled, reminder_schedule)
       VALUES ($1,'ANAK_KOS','Kos / asrama','["Halal"]'::jsonb,'[]'::jsonb,'Sedang',true,$2::jsonb)
       ON CONFLICT (user_id) DO NOTHING`,
      [IDS.raka, defaultReminders]
    );

    await client.query(
      `INSERT INTO budget_configs (user_id, is_monthly, daily_budget_idr, monthly_budget_idr, breakfast_percent, lunch_percent, dinner_percent, end_of_month_mode)
       VALUES ($1,false,25000,750000,30,40,30,true)
       ON CONFLICT (user_id) DO NOTHING`,
      [IDS.raka]
    );

    // 3. Saved locations around Kampus USU Medan
    const locations = [
      [IDS.loc1, IDS.raka, 'Kos Raka, Jl. Melati', 'Jl. Melati No. 14 · 8 warung hemat sekitar', 'Pintu 1 USU', 3.5621, 98.6565, true],
      [IDS.loc2, IDS.raka, 'Kampus USU — Fakultas Fasilkom', 'Jl. Universitas No. 9, Padang Bulan', 'Pintu 2 USU', 3.5629, 98.6598, false],
      [IDS.loc3, IDS.raka, 'Jl. Dr. Mansyur', 'Depan Minimarket · Padang Bulan', 'Dr. Mansyur', 3.5672, 98.6531, false],
    ] as const;

    for (const loc of locations) {
      await client.query(
        `INSERT INTO user_locations (id, user_id, label, address_detail, area_tag, latitude, longitude, is_active)
         VALUES ($1,$2,$3,$4,$5,$6,$7,$8)
         ON CONFLICT (id) DO NOTHING`,
        [...loc]
      );
    }

    // 4. TKPI Kemenkes RI Ingredients (30 local Indonesian items)
    const ingredients: Array<[string, string, string, number, number, number, number, number, string]> = [
      ['Telur ayam', 'LAUK', 'butir', 2500, 155, 12.6, 1.1, 10.6, 'TKPI-0401'],
      ['Tempe', 'LAUK', 'papan', 6000, 193, 19.0, 9.4, 7.7, 'TKPI-0302'],
      ['Tahu putih', 'LAUK', 'potong', 1500, 80, 10.9, 0.8, 4.7, 'TKPI-0301'],
      ['Bayam', 'SAYUR', 'ikat', 3000, 23, 2.9, 3.6, 0.4, 'TKPI-0501'],
      ['Kangkung', 'SAYUR', 'ikat', 3000, 28, 3.4, 3.9, 0.7, 'TKPI-0502'],
      ['Dada ayam', 'LAUK', '250g', 14000, 165, 31.0, 0.0, 3.6, 'TKPI-0412'],
      ['Beras putih', 'POKOK', '1kg', 14000, 360, 6.8, 78.9, 0.7, 'TKPI-0101'],
      ['Mie telur', 'POKOK', 'bungkus', 4000, 346, 11.0, 71.0, 1.5, 'TKPI-0115'],
      ['Sawi hijau', 'SAYUR', 'ikat', 3000, 22, 2.3, 4.0, 0.3, 'TKPI-0508'],
      ['Wortel', 'SAYUR', '250g', 4000, 36, 1.0, 7.9, 0.6, 'TKPI-0512'],
      ['Kentang', 'POKOK', '500g', 8000, 62, 2.1, 13.5, 0.2, 'TKPI-0120'],
      ['Bawang merah', 'BUMBU', '100g', 4000, 46, 1.5, 10.2, 0.3, 'TKPI-0701'],
      ['Bawang putih', 'BUMBU', '100g', 4500, 112, 4.5, 23.1, 0.2, 'TKPI-0702'],
      ['Cabai merah', 'BUMBU', '100g', 6000, 36, 1.0, 7.3, 0.3, 'TKPI-0705'],
      ['Kecap manis', 'BUMBU', 'botol', 9000, 217, 5.7, 52.0, 0.0, 'TKPI-0710'],
      ['Minyak goreng', 'BUMBU', '500ml', 9500, 884, 0.0, 0.0, 100.0, 'TKPI-0801'],
      ['Tomat', 'SAYUR', '250g', 4000, 24, 1.3, 4.7, 0.5, 'TKPI-0520'],
      ['Kol', 'SAYUR', '250g', 3500, 25, 1.4, 5.3, 0.2, 'TKPI-0515'],
      ['Tauge', 'SAYUR', '150g', 2500, 34, 3.7, 4.3, 1.2, 'TKPI-0518'],
      ['Ikan kembung', 'LAUK', '2 ekor', 16000, 125, 21.3, 2.2, 3.4, 'TKPI-0425'],
      ['Daging sapi', 'LAUK', '250g', 32000, 201, 18.8, 0.0, 14.0, 'TKPI-0430'],
      ['Santan', 'BUMBU', 'bungkus', 3500, 122, 2.0, 7.6, 10.0, 'TKPI-0812'],
      ['Kacang tanah', 'LAUK', '100g', 4500, 567, 25.8, 16.1, 49.2, 'TKPI-0310'],
      ['Daun bawang', 'BUMBU', 'ikat', 2000, 29, 1.8, 5.6, 0.4, 'TKPI-0709'],
      ['Garam', 'BUMBU', 'bungkus', 3000, 0, 0.0, 0.0, 0.0, 'TKPI-0790'],
      ['Gula pasir', 'BUMBU', '250g', 4500, 394, 0.0, 94.0, 0.0, 'TKPI-0791'],
      ['Labu siam', 'SAYUR', 'buah', 3000, 30, 0.6, 6.7, 0.1, 'TKPI-0525'],
      ['Buncis', 'SAYUR', '200g', 4000, 34, 2.4, 7.2, 0.3, 'TKPI-0528'],
      ['Jagung manis', 'SAYUR', '2 bonggol', 6000, 96, 3.4, 21.0, 1.5, 'TKPI-0530'],
      ['Pisang', 'BUAH', 'sisir', 12000, 108, 1.0, 24.3, 0.8, 'TKPI-0601'],
    ];

    for (const ing of ingredients) {
      await client.query(
        `INSERT INTO ingredients (name, category, default_unit, avg_price_idr, calories_per_100g, protein_per_100g, carbs_per_100g, fat_per_100g, tkpi_code)
         VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9)
         ON CONFLICT (name) DO UPDATE SET avg_price_idr = EXCLUDED.avg_price_idr`,
        ing
      );
    }

    const ingMapRes = await client.query<{ id: string; name: string }>('SELECT id, name FROM ingredients');
    const ingMap = new Map(ingMapRes.rows.map((r) => [r.name.toLowerCase(), r.id]));

    // 5. Warungs (10 around Kampus USU Medan, including all 6 Figma warungs)
    const staleDate = new Date(Date.now() - 40 * 24 * 60 * 60 * 1000).toISOString();
    const freshDate = new Date().toISOString();

    const warungs = [
      [IDS.w1, 'warung-bu-sri', 'Warung Bu Sri', 'Jl. Melati No. 8, dekat Pintu 1 USU', 'Jl. Melati No. 8, dekat gerbang kampus. 250 m dari kosmu, sekitar 4 menit jalan kaki.', 'Pintu 1 USU', 3.5632, 98.6552, '07.00', '21.00', JSON.stringify([['Senin – Jumat', '07.00 – 21.00'], ['Sabtu', '08.00 – 20.00'], ['Minggu', 'Tutup']]), 'Nasi · Ayam · Sayur · Rp8–15rb', 'Rp8–15rb', 9500, true, true, true, 4.8, 126, 'VERIFIED', 'img_warung_bu_sri', 0.40, 0.36, freshDate],
      [IDS.w2, 'kantin-teknik', 'Kantin Teknik', 'Jl. Almamater, Area Fakultas Teknik USU', 'Kantin favorit mahasiswa dengan porsi mengenyangkan dan harga ramah kantong.', 'Pintu 2 USU', 3.5605, 98.6592, '07.00', '16.00', JSON.stringify([['Senin – Jumat', '07.00 – 16.00'], ['Sabtu – Minggu', 'Tutup']]), 'Nasi · Mie · Minuman · Rp6–14rb', 'Rp6–14rb', 9000, true, true, true, 4.8, 126, 'VERIFIED', 'img_warung_kantin_teknik', 0.16, 0.25, freshDate],
      [IDS.w3, 'warteg-barokah', 'Warteg Barokah', 'Jl. Dr. Mansyur No. 22, Padang Bulan', 'Pilihan lauk rumahan lengkap setiap hari, bisa ambil setengah porsi.', 'Dr. Mansyur', 3.5649, 98.6540, '06.30', '21.30', JSON.stringify([['Setiap hari', '06.30 – 21.30']]), 'Nasi · Lauk · Sayur · Rp8–18rb', 'Rp8–18rb', 8000, true, true, true, 4.6, 89, 'VERIFIED', 'img_warung_bu_sri', 0.65, 0.56, staleDate],
      [IDS.w4, 'soto-lamongan-pak-budi', 'Soto Lamongan Pak Budi', 'Jl. Kenanga No. 5, dekat Pintu 3 USU', 'Kuah gurih kaldu ayam kampung dengan koya sepuasnya.', 'Pintu 3 USU', 3.5594, 98.6558, '09.00', '20.30', JSON.stringify([['Setiap hari', '09.00 – 20.30']]), 'Soto · Kuah · Rp10–14rb', 'Rp10–14rb', 12000, true, true, true, 4.7, 152, 'VERIFIED', 'img_warung_kantin_teknik', 0.80, 0.37, freshDate],
      [IDS.w5, 'warung-geprek-mas-agus', 'Warung Geprek Mas Agus', 'Jl. Melati No. 31, Padang Bulan', 'Ayam geprek renyah dengan pilihan level pedas 1 sampai 5.', 'Padang Bulan', 3.5639, 98.6579, '10.00', '22.00', JSON.stringify([['Setiap hari', '10.00 – 22.00']]), 'Ayam · Pedas · Rp12–18rb', 'Rp12–18rb', 13000, true, true, true, 4.8, 210, 'VERIFIED', 'img_warung_bu_sri', 0.24, 0.56, freshDate],
      [IDS.w6, 'kedai-mbak-yanti', 'Kedai Mbak Yanti', 'Jl. Melati Gang 2, dekat Pintu 1 USU', 'Sarapan bubur ayam hangat dan gorengan renyah tiap pagi.', 'Pintu 1 USU', 3.5614, 98.6557, '06.00', '11.00', JSON.stringify([['Setiap hari', '06.00 – 11.00']]), 'Sarapan · Bubur · Rp7–10rb', 'Rp7–10rb', 8000, false, true, false, 4.9, 180, 'VERIFIED', 'img_warung_kantin_teknik', 0.84, 0.62, freshDate],
      [IDS.w7, 'rm-padang-sederhana-usu', 'Warung Padang Anak Kos', 'Jl. Dr. Mansyur No. 88', 'Nasi padang paket mahasiswa lauk telur atau ayam.', 'Dr. Mansyur', 3.5665, 98.6520, '08.00', '22.00', JSON.stringify([['Setiap hari', '08.00 – 22.00']]), 'Padang · Nasi · Rp10–18rb', 'Rp10–18rb', 10000, true, true, true, 4.7, 96, 'VERIFIED', 'img_warung_bu_sri', 0.52, 0.22, freshDate],
      [IDS.w8, 'warung-pecel-bu-tini', 'Warung Pecel & Sayur Bu Tini', 'Jl. Setiabudi No. 41', 'Sayur rebus segar dengan bumbu kacang buatan sendiri.', 'Setiabudi', 3.5655, 98.6498, '07.00', '15.00', JSON.stringify([['Senin – Sabtu', '07.00 – 15.00']]), 'Sayur · Pecel · Rp8–12rb', 'Rp8–12rb', 8500, true, true, true, 4.6, 64, 'VERIFIED', 'img_warung_kantin_teknik', 0.30, 0.70, staleDate],
      [IDS.w9, 'dapur-sehat-pintu-4', 'Dapur Sehat Pintu 4', 'Jl. Jamin Ginting, Pintu 4 USU', 'Paket nasi merah, dada ayam panggang, dan lalapan.', 'Pintu 4 USU', 3.5582, 98.6612, '09.00', '21.00', JSON.stringify([['Setiap hari', '09.00 – 21.00']]), 'Sehat · Tinggi Protein · Rp14–20rb', 'Rp14–20rb', 14000, true, true, true, 4.8, 77, 'VERIFIED', 'img_warung_bu_sri', 0.72, 0.72, freshDate],
      [IDS.w10, 'angkringan-kampus-padang-bulan', 'Angkringan Kampus Padang Bulan', 'Jl. Padang Bulan No. 12', 'Menu makan malam super hemat mulai Rp3.000.', 'Padang Bulan', 3.5610, 98.6535, '17.00', '23.30', JSON.stringify([['Setiap hari', '17.00 – 23.30']]), 'Malam · Hemat · Rp5–12rb', 'Rp5–12rb', 7000, true, true, true, 4.5, 118, 'VERIFIED', 'img_warung_kantin_teknik', 0.14, 0.44, freshDate],
    ] as const;

    for (const w of warungs) {
      await client.query(
        `INSERT INTO warungs (
          id, slug, name, address, description, area_tag, latitude, longitude,
          open_time, close_time, hours_json, categories, price_range, lowest_price_idr,
          accepts_qris, is_halal, is_open, rating_avg, review_count, verification_status,
          drawable_key, map_x_fraction, map_y_fraction, last_price_survey_at
        ) VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11::jsonb,$12,$13,$14,$15,$16,$17,$18,$19,$20,$21,$22,$23,$24)
        ON CONFLICT (slug) DO UPDATE SET
          name = EXCLUDED.name,
          latitude = EXCLUDED.latitude,
          longitude = EXCLUDED.longitude,
          lowest_price_idr = EXCLUDED.lowest_price_idr`,
        [...w]
      );
    }

    // 6. Recipes (5 published/draft Figma + 2 IN_REVIEW for Admin queue)
    const recipes = [
      [IDS.r1, 'tumis-bayam-tempe-telur-dadar', IDS.rina, 'Tumis Bayam Tempe + Telur Dadar', 'Lauk sayur andalan anak kos. Bahannya murah, 20 menit jadi, cocok untuk makan malam hemat.', 'img_menu_tumis_bayam_tempe_telur', 'Hemat', 'Mudah', 2, 20, 'STOVE', 6000, 6000, 420, 22, 48, 14, true, 'PUBLISHED', 1840, 112, 4.8, 126],
      [IDS.r2, 'nasi-goreng-kampung-telur-ceplok', IDS.dimas, 'Nasi Goreng Kampung Telur Ceplok', 'Nasi goreng bumbu iris sederhana dengan telur ceplok setengah matang dan acar timun.', 'img_menu_nasi_goreng_telur', 'Hemat', 'Mudah', 1, 15, 'STOVE', 7000, 7000, 480, 16, 66, 15, true, 'PUBLISHED', 2140, 140, 4.7, 203],
      [IDS.r3, 'orek-tempe-telur', IDS.rina, 'Orek Tempe Telur', 'Manis gurih pedas, tahan sampai 2 hari disimpan di wadah tertutup.', 'img_menu_nasi_tempe_orek_bayam', 'Hemat', 'Mudah', 2, 15, 'STOVE', 5000, 8000, 370, 19, 32, 16, true, 'PUBLISHED', 980, 64, 4.7, 88],
      [IDS.r4, 'sayur-sop-ayam-hemat', IDS.yanti, 'Sayur Sop Ayam Hemat', 'Kuah hangat penuh sayuran wortel, kentang, dan potongan ayam segar.', 'img_menu_sayur_sop_ayam', 'Sayur', 'Mudah', 3, 25, 'STOVE', 9000, 5000, 310, 18, 34, 9, true, 'PUBLISHED', 1320, 89, 4.9, 145],
      [IDS.r5, 'cah-kangkung-bawang', IDS.raka, 'Cah Kangkung Bawang', 'Tumis kangkung super cepat 10 menit dengan bawang putih dan sedikit cabai.', 'img_menu_cah_kangkung_bawang', 'Sayur', 'Mudah', 2, 10, 'STOVE', 4500, 6500, 180, 6, 14, 8, true, 'PUBLISHED', 1200, 86, 4.8, 114],
      [IDS.r6, 'rice-cooker-ayam-kecap-buncis', IDS.dimas, 'Ayam Kecap Rice Cooker + Buncis', 'Masak satu wadah rice cooker buat anak kos tanpa kompor! Hemat gas & cuci piring.', 'img_menu_nasi_ayam_bakar_kangkung', 'Tinggi Protein', 'Mudah', 2, 25, 'RICE_COOKER', 9500, 6500, 495, 28, 52, 14, true, 'IN_REVIEW', 0, 0, 4.8, 0],
      [IDS.r7, 'telur-dadar-sayur-crispy', IDS.raka, 'Telur Dadar Sayur Crispy Hemat', 'Campuran telur, wortel parut, daun bawang, dan kol untuk sarapan kilat Rp4.000.', 'img_menu_telur_dadar_sayur', 'Sarapan', 'Mudah', 1, 10, 'STOVE', 4500, 5500, 290, 15, 16, 16, true, 'IN_REVIEW', 0, 0, 4.6, 0],
    ] as const;

    for (const r of recipes) {
      await client.query(
        `INSERT INTO recipes (
          id, slug, author_id, title, short_story, drawable_key, category, difficulty,
          servings, cook_time_minutes, cook_tool, estimated_cost_per_serving, savings_vs_buy,
          calories_per_serving, protein_per_serving, carbs_per_serving, fat_per_serving,
          is_public, status, views_count, saves_count, rating_avg, review_count
        ) VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11,$12,$13,$14,$15,$16,$17,$18,$19,$20,$21,$22,$23)
        ON CONFLICT (slug) DO NOTHING`,
        [...r]
      );
    }

    // Recipe ingredient groups, ingredients & steps (idempotent check)
    const recipeDetails: Array<{
      id: string;
      ings: Array<[string, string, number, string]>;
      steps: Array<[number, string, string, string, number]>;
    }> = [
      {
        id: IDS.r1,
        ings: [
          ['Bayam', '1 ikat', 3000, 'Bahan utama'],
          ['Tempe', '1/2 papan', 3000, 'Bahan utama'],
          ['Telur ayam', '2 butir', 5000, 'Bahan utama'],
          ['Bawang putih', '3 siung', 1000, 'Bumbu'],
          ['Kecap manis', '1 sdm', 1000, 'Bumbu'],
        ],
        steps: [
          [1, 'Potong tempe dadu dan siangi bayam atau kangkung. Kocok telur dengan sedikit garam.', 'Tempe & sayur · Telur 2 butir', 'Timer persiapan bahan', 180],
          [2, 'Goreng tempe sampai kecokelatan, lalu buat telur dadar hangat.', 'Tempe & 2 butir telur · Api sedang', 'Timer goreng tempe', 360],
          [3, 'Tumis bawang dan cabai sampai harum, masukkan bayam dan tempe, beri kecap.', 'Sayur & bumbu iris · Api besar · 2 menit', 'Timer tumis sayur', 120],
          [4, 'Sajikan tumis sayur tempe hangat bersama telur dadar dan nasi putih.', 'Telur dadar · Nasi hangat', 'Siap disajikan', 60],
        ],
      },
      {
        id: IDS.r2,
        ings: [
          ['Beras putih', '1 porsi nasi', 2500, 'Bahan utama'],
          ['Telur ayam', '1 butir', 2500, 'Bahan utama'],
          ['Bawang merah', '3 siung', 1000, 'Bumbu'],
          ['Kecap manis', '1 sdm', 1000, 'Bumbu'],
        ],
        steps: [
          [1, 'Iris tipis bawang merah, bawang putih, dan cabai merah.', 'Bumbu iris · Api sedang', 'Persiapan bumbu', 120],
          [2, 'Ceplok telur setengah matang lalu sisihkan.', 'Telur 1 butir', 'Timer telur ceplok', 150],
          [3, 'Tumis bumbu, masukkan nasi dan kecap manis, aduk rata hingga harum.', 'Nasi & kecap · Api besar', 'Timer nasi goreng', 240],
        ],
      },
      {
        id: IDS.r3,
        ings: [
          ['Tempe', '1 papan kecil', 4000, 'Bahan utama'],
          ['Telur ayam', '1 butir', 2500, 'Bahan utama'],
          ['Kecap manis', '2 sdm', 1500, 'Bumbu'],
          ['Bawang merah', '3 siung', 1000, 'Bumbu'],
        ],
        steps: [
          [1, 'Potong tempe korek api lalu goreng setengah kering.', 'Tempe 1 papan', 'Timer goreng tempe', 240],
          [2, 'Tumis bawang & cabai, masukkan telur orak-arik lalu tempe dan kecap.', 'Api sedang', 'Timer orek tempe', 240],
        ],
      },
      {
        id: IDS.r4,
        ings: [
          ['Dada ayam', '150g', 8500, 'Bahan utama'],
          ['Wortel', '1 buah', 2000, 'Sayuran'],
          ['Kentang', '1 buah', 2500, 'Sayuran'],
          ['Daun bawang', '1 batang', 1000, 'Bumbu'],
        ],
        steps: [
          [1, 'Rebus dada ayam hingga empuk, potong dadu.', 'Ayam & air 700ml', 'Timer rebus ayam', 600],
          [2, 'Masukkan wortel dan kentang, masak hingga lunak.', 'Sayur sop', 'Timer masak sayur', 420],
          [3, 'Bumbui garam, lada, dan taburi daun bawang.', 'Bumbu sop', 'Siap sajikan', 120],
        ],
      },
      {
        id: IDS.r5,
        ings: [
          ['Kangkung', '1 ikat', 3000, 'Bahan utama'],
          ['Bawang putih', '3 siung', 1000, 'Bumbu'],
          ['Cabai merah', '2 buah', 1500, 'Bumbu'],
        ],
        steps: [
          [1, 'Cuci bersih kangkung, iris bawang putih dan cabai.', 'Kangkung 1 ikat', 'Persiapan', 120],
          [2, 'Tumis bawang hingga wangi, masukkan kangkung dengan api besar 2 menit.', 'Api besar', 'Timer tumis', 120],
        ],
      },
      {
        id: IDS.r6,
        ings: [
          ['Dada ayam', '200g', 11000, 'Bahan utama'],
          ['Buncis', '100g', 2500, 'Sayuran'],
          ['Kecap manis', '2 sdm', 1500, 'Bumbu'],
          ['Bawang putih', '3 siung', 1000, 'Bumbu'],
        ],
        steps: [
          [1, 'Marinasi potongan ayam dengan kecap manis dan bawang putih.', 'Marinasi', 'Timer marinasi', 300],
          [2, 'Masukkan ke rice cooker, tekan mode cook selama 20 menit lalu tambah buncis.', 'Rice cooker', 'Timer cook', 1200],
        ],
      },
      {
        id: IDS.r7,
        ings: [
          ['Telur ayam', '2 butir', 5000, 'Bahan utama'],
          ['Wortel', '1/2 buah', 1000, 'Sayuran'],
          ['Kol', '50g', 1000, 'Sayuran'],
          ['Daun bawang', '1 batang', 500, 'Bumbu'],
        ],
        steps: [
          [1, 'Kocok telur bersama irisan wortel, kol, dan daun bawang.', 'Sayur & telur', 'Kocok', 90],
          [2, 'Goreng di minyak panas tipis sampai kedua sisi crispy.', 'Api sedang', 'Timer goreng', 240],
        ],
      },
    ];

    for (const rd of recipeDetails) {
      const exists = await client.query('SELECT 1 FROM recipe_ingredient_groups WHERE recipe_id = $1 LIMIT 1', [rd.id]);
      if (exists.rowCount && exists.rowCount > 0) continue;

      const groupNames = Array.from(new Set(rd.ings.map((i) => i[3])));
      const gMap = new Map<string, string>();
      for (let gi = 0; gi < groupNames.length; gi++) {
        const gRes = await client.query<{ id: string }>(
          'INSERT INTO recipe_ingredient_groups (recipe_id, name, sort_order) VALUES ($1,$2,$3) RETURNING id',
          [rd.id, groupNames[gi], gi]
        );
        gMap.set(groupNames[gi], gRes.rows[0].id);
      }

      for (let ii = 0; ii < rd.ings.length; ii++) {
        const [name, amt, price, grp] = rd.ings[ii];
        await client.query(
          `INSERT INTO recipe_ingredients (group_id, recipe_id, ingredient_id, name, amount_label, estimated_price_idr, sort_order)
           VALUES ($1,$2,$3,$4,$5,$6,$7)`,
          [gMap.get(grp), rd.id, ingMap.get(name.toLowerCase()) || null, name, amt, price, ii]
        );
      }

      for (const st of rd.steps) {
        await client.query(
          `INSERT INTO recipe_steps (recipe_id, step_number, instruction, prep_summary, timer_label, duration_seconds)
           VALUES ($1,$2,$3,$4,$5,$6)`,
          [rd.id, ...st]
        );
      }
    }

    // 7. Warung Menus (13 Figma menus + 2 extra USU menus)
    const menus = [
      [IDS.m1, 'nasi-ayam-bakar-kangkung', IDS.w1, IDS.r5, 'Nasi + Ayam Bakar + Tumis Kangkung', 15000, 9000, 'Tinggi Protein', 520, 28, 62, 14, 7, 25, 'Sesuai budget', false, '["Tinggi Protein","Makan siang","Favorit"]', 4.8, 126, 'img_menu_nasi_ayam_bakar_kangkung'],
      [IDS.m2, 'nasi-telur-balado-sayur-sop', IDS.w1, IDS.r4, 'Nasi + Telur Balado + Sayur Sop', 10000, 6000, 'Hemat', 430, 18, 58, 11, 5, 20, 'Hemat', true, '["Hemat","Di bawah Rp10rb","Sayur & Buah"]', 4.7, 94, 'img_menu_nasi_telur_balado_sop'],
      [IDS.m3, 'ayam-geprek', IDS.w5, null, 'Ayam Geprek', 13000, 8500, 'Tinggi Protein', 540, 30, 56, 18, 4, 20, 'Sesuai budget', false, '["Pedas","Tinggi Protein"]', 4.8, 210, 'img_menu_ayam_geprek'],
      [IDS.m4, 'soto-ayam', IDS.w4, null, 'Soto Ayam', 12000, 7500, 'Hemat', 390, 22, 46, 10, 4, 25, 'Sesuai budget', false, '["Berkuah","Hemat"]', 4.7, 152, 'img_menu_soto_ayam'],
      [IDS.m5, 'gado-gado', IDS.w2, null, 'Gado-gado', 11000, 7000, 'Sayur & Buah', 380, 14, 48, 13, 9, 15, 'Sehat', false, '["Sayur & Buah","Tanpa Masak"]', 4.6, 87, 'img_menu_gado_gado'],
      [IDS.m6, 'bubur-ayam-telur', IDS.w6, null, 'Bubur Ayam + Telur', 8000, 4500, 'Sarapan', 320, 14, 45, 8, 3, 15, 'Hemat', true, '["Sarapan","Hemat","Di bawah Rp10rb"]', 4.9, 180, 'img_menu_bubur_ayam'],
      [IDS.m7, 'mie-kuah-telur-sawi', IDS.w2, null, 'Mie Kuah Telur Sawi', 9000, 5000, 'Hemat', 410, 15, 59, 12, 4, 10, 'Hemat', true, '["Hemat","Cepat","Di bawah Rp10rb"]', 4.6, 74, 'img_menu_mie_kuah_telur_sawi'],
      [IDS.m8, 'nasi-ikan-goreng-lalapan', IDS.w3, null, 'Nasi Ikan Goreng Lalapan', 14000, 8000, 'Tinggi Protein', 490, 26, 54, 15, 5, 20, 'Sesuai budget', false, '["Tinggi Protein","Lalapan"]', 4.7, 63, 'img_menu_nasi_ikan_goreng_lalapan'],
      [IDS.m9, 'nasi-tempe-orek-bayam', IDS.w1, IDS.r3, 'Nasi Tempe Orek Bayam', 9500, 5000, 'Hemat', 395, 16, 54, 11, 7, 15, 'Hemat', true, '["Hemat","Sayur & Buah","Di bawah Rp10rb"]', 4.7, 112, 'img_menu_nasi_tempe_orek_bayam'],
      [IDS.m10, 'nasi-telur-ceplok-hemat', IDS.w3, null, 'Nasi Telur Ceplok Hemat', 8000, 3500, 'Hemat', 310, 12, 44, 8, 3, 10, 'Super hemat', true, '["Hemat","Akhir bulan","Makan malam"]', 4.5, 48, 'img_menu_nasi_telur_ceplok'],
      [IDS.m11, 'telur-dadar-sayur', IDS.w3, IDS.r7, 'Telur Dadar Sayur', 8000, 4500, 'Sarapan', 260, 14, 18, 14, 4, 12, 'Hemat', true, '["Sarapan","Hemat"]', 4.6, 61, 'img_menu_telur_dadar_sayur'],
      [IDS.m12, 'semur-daging-sapi', IDS.w7, null, 'Semur Daging Sapi', 22000, 16000, 'Tinggi Protein', 580, 32, 42, 22, 4, 45, 'Spesial', false, '["Tinggi Protein"]', 4.8, 72, 'img_menu_semur_daging'],
      [IDS.m13, 'ayam-bumbu-rendang', IDS.w7, null, 'Ayam Bumbu Rendang', 18000, 13000, 'Tinggi Protein', 560, 29, 44, 24, 5, 40, 'Favorit', false, '["Tinggi Protein","Rendang"]', 4.9, 91, 'img_menu_ayam_bumbu_rendang'],
      [IDS.m14, 'pecel-sayur-telur-rebus', IDS.w8, null, 'Pecel Sayur + Telur Rebus', 9500, 5500, 'Sayur & Buah', 340, 16, 42, 10, 8, 10, 'Hemat', true, '["Sayur & Buah","Hemat","Sehat"]', 4.7, 52, 'img_menu_gado_gado'],
      [IDS.m15, 'nasi-merah-dada-ayam', IDS.w9, null, 'Nasi Merah Dada Ayam Panggang', 16000, 11000, 'Tinggi Protein', 460, 36, 48, 9, 6, 15, 'Sehat', false, '["Tinggi Protein","Sehat"]', 4.9, 68, 'img_menu_nasi_ayam_bakar_kangkung'],
    ] as const;

    for (const m of menus) {
      await client.query(
        `INSERT INTO warung_menus (
          id, slug, warung_id, linked_recipe_id, name, price_idr, cook_cost_idr, category,
          calories_kcal, protein_g, carbs_g, fat_g, fiber_g, prep_minutes, badge_label,
          is_hemat, tags, rating_avg, review_count, drawable_key
        ) VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11,$12,$13,$14,$15,$16,$17::jsonb,$18,$19,$20)
        ON CONFLICT (slug) DO NOTHING`,
        [...m]
      );
    }

    // 8. Initial Expenses for Raka (idempotent check)
    const expCount = await client.query('SELECT COUNT(*)::int AS cnt FROM expense_logs WHERE user_id = $1', [IDS.raka]);
    if (expCount.rows[0].cnt === 0) {
      const expenseSeed = [
        [IDS.raka, 0, 'SARAPAN', 'BELI_JADI', 'Bubur Ayam + Telur', 8000, 320, 14, 45, 8, 'Sarapan hangat di dekat gerbang.', 'img_menu_bubur_ayam'],
        [IDS.raka, 0, 'SIANG', 'BELI_JADI', 'Nasi + Telur Balado + Sayur Sop', 10000, 430, 18, 58, 11, 'Makan siang di Warung Bu Sri.', 'img_menu_nasi_telur_balado_sop'],
        [IDS.raka, 1, 'MALAM', 'MASAK_SENDIRI', 'Tumis Bayam Tempe + Telur Dadar', 6000, 420, 22, 48, 14, 'Masak sendiri di kos lebih hemat!', 'img_menu_tumis_bayam_tempe_telur'],
        [IDS.raka, 1, 'SIANG', 'BELI_JADI', 'Soto Ayam Lamongan', 12000, 390, 22, 46, 10, 'Pak Budi koya sepuasnya.', 'img_menu_soto_ayam'],
        [IDS.raka, 2, 'SARAPAN', 'BELI_JADI', 'Telur Dadar Sayur', 8000, 260, 14, 18, 14, 'Pagi sebelum kuliah.', 'img_menu_telur_dadar_sayur'],
        [IDS.raka, 2, 'SIANG', 'BELI_JADI', 'Nasi + Ayam Bakar + Tumis Kangkung', 15000, 520, 28, 62, 14, 'Porsi jumbo buat seharian.', 'img_menu_nasi_ayam_bakar_kangkung'],
        [IDS.raka, 3, 'MALAM', 'MASAK_SENDIRI', 'Orek Tempe Telur', 5000, 370, 19, 32, 16, 'Batch cook buat besok.', 'img_menu_nasi_tempe_orek_bayam'],
      ] as const;

      for (const [uid, daysAgo, slot, src, title, amt, cal, pro, carb, fat, note, drw] of expenseSeed) {
        await client.query(
          `INSERT INTO expense_logs (user_id, spent_date, meal_slot, source_type, item_title, amount_idr, calories, protein_g, carbs_g, fat_g, note, drawable_key)
           VALUES ($1, CURRENT_DATE - $2::int, $3, $4, $5, $6, $7, $8, $9, $10, $11, $12)`,
          [uid, daysAgo, slot, src, title, amt, cal, pro, carb, fat, note, drw]
        );
      }
    }

    // 9. Reviews
    const revCount = await client.query('SELECT COUNT(*)::int AS cnt FROM reviews');
    if (revCount.rows[0].cnt === 0) {
      await client.query(
        `INSERT INTO reviews (user_id, menu_id, warung_id, rating, comment, tags) VALUES
         ($1,$4,$6,5,'Porsinya banyak banget buat harga Rp15.000. Ayam bakarnya empuk dan bumbunya meresap.','["Enak","Porsi pas"]'::jsonb),
         ($2,$4,$6,5,'Tumis kangkungnya masih segar dan nggak terlalu berminyak. Langganan makan siang!','["Hemat","Bersih"]'::jsonb),
         ($3,$5,$6,4,'Rasanya mantap, cuma kalau jam 12 siang agak antri sedikit.','["Enak"]'::jsonb)`,
        [IDS.dimas, IDS.nadia, IDS.fajar, IDS.m1, IDS.m2, IDS.w1]
      );
    }

    // 10. Comments & Recooks
    await client.query(
      `INSERT INTO comments (id, recipe_id, user_id, parent_comment_id, body, likes_count) VALUES
       ($1,$5,$6,null,'Kalau tidak ada bayam, bisa diganti kangkung?',12),
       ($2,$5,$7,$1,'Bisa banget! Malah lebih renyah kalau ditumis api besar sebentar.',5),
       ($3,$5,$8,null,'Barusan recook buat makan malam, modal Rp12.000 bisa jadi 2 porsi. Mantap!',24),
       ($4,$5,$6,null,'Mau makan hemat tiap hari? Klik link di bio, diskon 90%!!! Buruan sebelum habis',0)
       ON CONFLICT (id) DO NOTHING`,
      [IDS.cm1, IDS.cm1r, IDS.cm2, IDS.cm3, IDS.r1, IDS.fajar, IDS.rina, IDS.nadia]
    );

    const recookCnt = await client.query('SELECT COUNT(*)::int AS cnt FROM recooks');
    if (recookCnt.rows[0].cnt === 0) {
      await client.query(
        `INSERT INTO recooks (recipe_id, user_id, caption, rating) VALUES
         ($1,$2,'Super gampang dan enak banget buat makan malam anak kos!',5),
         ($1,$3,'Saya tambah sedikit cabai rawit, makin mantap.',5)`,
        [IDS.r1, IDS.nadia, IDS.fajar]
      );
    }

    // 11. Follows, Collections & Favorites
    await client.query(
      `INSERT INTO user_follows (follower_id, creator_id) VALUES ($1,$2) ON CONFLICT DO NOTHING`,
      [IDS.raka, IDS.dimas]
    );

    const cols = [
      [IDS.col1, IDS.raka, 'Semua Tersimpan', '#D6F2E9', 'img_cari_under10k'],
      [IDS.col2, IDS.raka, 'Akhir Bulan', '#FEF3D2', 'img_cari_15min'],
      [IDS.col3, IDS.raka, 'Masak 15 Menit', '#FDE7D6', 'img_cari_no_cook'],
      [IDS.col4, IDS.raka, 'Tinggi Protein', '#E8F1FC', 'img_cari_protein'],
    ] as const;
    for (const c of cols) {
      await client.query(
        `INSERT INTO collections (id, user_id, name, color_hex, drawable_key) VALUES ($1,$2,$3,$4,$5) ON CONFLICT (id) DO NOTHING`,
        [...c]
      );
    }
    await client.query(
      `INSERT INTO collection_items (collection_id, recipe_id) VALUES ($1,$3),($1,$4),($2,$3) ON CONFLICT DO NOTHING`,
      [IDS.col1, IDS.col2, IDS.r1, IDS.r2]
    );

    const favs = [
      [IDS.raka, 'MENU', IDS.m1],
      [IDS.raka, 'MENU', IDS.m2],
      [IDS.raka, 'MENU', IDS.m6],
      [IDS.raka, 'RECIPE', IDS.r1],
      [IDS.raka, 'RECIPE', IDS.r2],
    ] as const;
    for (const f of favs) {
      await client.query(
        `INSERT INTO user_favorites (user_id, target_type, target_id) VALUES ($1,$2,$3) ON CONFLICT DO NOTHING`,
        [...f]
      );
    }

    // 12. Active Meal Plan & Shopping List for Raka
    await client.query(
      `INSERT INTO meal_plans (id, user_id, title, days_count, daily_budget_idr, total_estimated_idr, is_active)
       VALUES ($1,$2,'Rencana Mingguan Hemat USU',7,25000,142000,true)
       ON CONFLICT (id) DO NOTHING`,
      [IDS.plan1, IDS.raka]
    );

    const slotCnt = await client.query('SELECT COUNT(*)::int AS cnt FROM meal_plan_slots WHERE meal_plan_id = $1', [IDS.plan1]);
    if (slotCnt.rows[0].cnt === 0) {
      const days = [
        ['Sen', '16', 'Senin, 16 November'],
        ['Sel', '17', 'Selasa, 17 November'],
        ['Rab', '18', 'Rabu, 18 November'],
        ['Kam', '19', 'Kamis, 19 November'],
        ['Jum', '20', 'Jumat, 20 November'],
        ['Sab', '21', 'Sabtu, 21 November'],
        ['Min', '22', 'Minggu, 22 November'],
      ];
      const bMeals = [
        [IDS.m6, 'Bubur Ayam + Telur', 8000, 320, 'img_menu_bubur_ayam'],
        [IDS.m11, 'Telur Dadar Sayur', 8000, 260, 'img_menu_telur_dadar_sayur'],
      ];
      const lMeals = [
        [IDS.m2, 'Nasi + Telur Balado + Sayur Sop', 10000, 430, 'img_menu_nasi_telur_balado_sop'],
        [IDS.m4, 'Soto Ayam', 12000, 390, 'img_menu_soto_ayam'],
        [IDS.m5, 'Gado-gado', 11000, 380, 'img_menu_gado_gado'],
      ];
      const dMeals = [
        [IDS.m9, 'Nasi Tempe Orek Bayam', 9500, 395, 'img_menu_nasi_tempe_orek_bayam'],
        [IDS.m7, 'Mie Kuah Telur Sawi', 9000, 410, 'img_menu_mie_kuah_telur_sawi'],
      ];
      for (let i = 0; i < days.length; i++) {
        const [ds, dn, fl] = days[i];
        const b = bMeals[i % bMeals.length];
        const l = lMeals[i % lMeals.length];
        const d = dMeals[i % dMeals.length];
        for (const [slot, item] of [['SARAPAN', b], ['SIANG', l], ['MALAM', d]] as const) {
          await client.query(
            `INSERT INTO meal_plan_slots (meal_plan_id, day_index, day_short, date_number, full_date_label, meal_slot, menu_id, title, price_idr, calories, drawable_key)
             VALUES ($1,$2,$3,$4,$5,$6,$7,$8,$9,$10,$11)`,
            [IDS.plan1, i, ds, dn, fl, slot, item[0], item[1], item[2], item[3], item[4]]
          );
        }
      }
    }

    const shopCnt = await client.query('SELECT COUNT(*)::int AS cnt FROM shopping_list_items WHERE meal_plan_id = $1', [IDS.plan1]);
    if (shopCnt.rows[0].cnt === 0) {
      const shopItems = [
        ['Telur ayam', '10 butir', 25000, 'Lauk & Protein', false],
        ['Tempe', '3 papan', 18000, 'Lauk & Protein', true],
        ['Bayam segar', '3 ikat', 9000, 'Sayur & Buah', false],
        ['Kangkung', '2 ikat', 6000, 'Sayur & Buah', false],
        ['Wortel & kentang', '500 g', 12000, 'Sayur & Buah', false],
        ['Bawang merah & putih', '200 g', 8500, 'Bumbu Dapur', true],
        ['Kecap manis', '1 botol kecil', 9000, 'Bumbu Dapur', false],
      ] as const;
      for (const s of shopItems) {
        await client.query(
          `INSERT INTO shopping_list_items (meal_plan_id, name, qty_label, estimated_price_idr, category, is_checked)
           VALUES ($1,$2,$3,$4,$5,$6)`,
          [IDS.plan1, ...s]
        );
      }
    }

    // 13. Badges & User Badges
    const badges = [
      ['MASTER_HEMAT', 'Master Hemat', 'Makan sesuai budget 7 hari berturut-turut', 7, 'img_ilustrasi_uang'],
      ['PEJUANG_SAYUR', 'Pejuang Sayur', 'Konsumsi menu bersayur 5 kali dalam seminggu', 5, 'img_ilustrasi_sayur'],
      ['KOKI_KOS', 'Koki Kos', 'Memasak sendiri 3 resep Pangora', 3, 'img_ilustrasi_koki'],
      ['SARAPAN_RAJIN', 'Sarapan Rajin', 'Catat sarapan 14 hari', 14, 'img_pengingat_sarapan'],
      ['STREAK_30', 'Streak 30 Hari', 'Pertahankan streak hemat 30 hari', 30, 'img_ilustrasi_api'],
      ['JUARA_BUDGET', 'Juara Budget', 'Hemat Rp200.000 dalam sebulan', 200000, 'img_ilustrasi_piala'],
    ] as const;
    for (const b of badges) {
      await client.query(
        `INSERT INTO badges (code, title, description, target_value, drawable_key)
         VALUES ($1,$2,$3,$4,$5) ON CONFLICT (code) DO NOTHING`,
        [...b]
      );
    }
    const badgeRows = await client.query<{ id: string; code: string }>('SELECT id, code FROM badges');
    for (const b of badgeRows.rows) {
      const unlocked = ['MASTER_HEMAT', 'PEJUANG_SAYUR', 'KOKI_KOS'].includes(b.code);
      const prog = unlocked ? 100 : b.code === 'SARAPAN_RAJIN' ? 8 : b.code === 'STREAK_30' ? 9 : 64000;
      await client.query(
        `INSERT INTO user_badges (user_id, badge_id, progress_value, unlocked, unlocked_at)
         VALUES ($1,$2,$3,$4,$5) ON CONFLICT DO NOTHING`,
        [IDS.raka, b.id, prog, unlocked, unlocked ? new Date().toISOString() : null]
      );
    }

    // 14. Notifications
    const notifCnt = await client.query('SELECT COUNT(*)::int AS cnt FROM notifications WHERE user_id = $1', [IDS.raka]);
    if (notifCnt.rows[0].cnt === 0) {
      await client.query(
        `INSERT INTO notifications (user_id, group_label, type, title, body, is_unread) VALUES
         ($1,'Hari ini','budget','Sisa budget hari ini Rp7.000','Kamu masih aman! Cek rekomendasi makan malam hemat di dekat kos.',true),
         ($1,'Hari ini','recipe','Recook baru di resep Cah Kangkung Bawang','Sari W. baru saja mengirim hasil masakan dari resepmu.',true),
         ($1,'Kemarin','system','Tantangan mingguan 5/7 hari!','Tinggal 2 hari lagi untuk membuka lencana baru.',false)`,
        [IDS.raka]
      );
    }

    // 15. Help Articles (FAQs)
    const helpCnt = await client.query('SELECT COUNT(*)::int AS cnt FROM help_articles');
    if (helpCnt.rows[0].cnt === 0) {
      const faqs = [
        ['Budget', 'Bagaimana cara mengatur budget harian atau bulanan?', 'Buka tab Profil > Edit Budget. Kamu bisa memilih mode Per Hari atau Per Bulan dan mengatur pembagian sarapan, siang, dan malam.', 1],
        ['Budget', 'Apakah saya bisa mengaktifkan mode akhir bulan?', 'Ya, aktifkan Mode Akhir Bulan di pengaturan budget agar rekomendasi otomatis memprioritaskan menu Rp10.000 ke bawah.', 2],
        ['Scan Bahan', 'Kenapa bahan makanan belum terbaca kamera?', 'Pastikan pencahayaan cukup terang, keluarkan bahan dari kantong plastik, dan tahan kamera 2 detik agar fokus.', 3],
        ['Scan Bahan', 'Apakah bisa menambahkan bahan secara manual?', 'Tentu! Tekan tombol Periksa / Tambah Manual untuk mengetik bahan yang ada di dapurmu.', 4],
        ['Rencana', 'Bagaimana cara membagikan daftar belanja ke WhatsApp?', 'Buka tab Rencana > Daftar Belanja lalu ketuk tombol Bagikan Daftar di bagian bawah.', 5],
        ['Akun & Kreator', 'Berapa lama proses tinjauan resep baru?', 'Tim moderator Pangora meninjau foto, bahan, dan estimasi harga resep biasanya kurang dari 24 jam.', 6],
      ] as const;
      for (const f of faqs) {
        await client.query(
          'INSERT INTO help_articles (topic, question, answer, sort_order) VALUES ($1,$2,$3,$4)',
          [...f]
        );
      }
    }

    // 16. Admin Demo Data: Reports, Warung Proposals, Banners, Challenges, Tickets, Settings, Audit Logs
    const repCnt = await client.query('SELECT COUNT(*)::int AS cnt FROM moderation_reports');
    if (repCnt.rows[0].cnt === 0) {
      await client.query(
        `INSERT INTO moderation_reports (reporter_id, target_type, target_id, target_preview, reason, status) VALUES
         ($1,'COMMENT',$3,'Mau makan hemat tiap hari? Klik link di bio, diskon 90%!!!','Spam / promosi mencurigakan','PENDING'),
         ($2,'RECOOK',$4,'Foto buram tidak sesuai resep asli','Konten tidak relevan','PENDING'),
         ($1,'REVIEW',$5,'Ulasan menggunakan kata kasar','Bahasa tidak pantas','RESOLVED')`,
        [IDS.nadia, IDS.fajar, IDS.cm3, IDS.r1, IDS.m3]
      );
    }

    const propCnt = await client.query('SELECT COUNT(*)::int AS cnt FROM warung_proposals');
    if (propCnt.rows[0].cnt === 0) {
      await client.query(
        `INSERT INTO warung_proposals (submitted_by, warung_name, address, area_tag, menu_sample, suggested_price_idr, latitude, longitude, status) VALUES
         ($1,'Warung Mba Lis Pintu 2','Jl. Universitas No. 18','Pintu 2 USU','Nasi Ayam Penyet + Es Teh',12000,3.5625,98.6602,'PENDING'),
         ($2,'Mie Aceh Mahasiswa Dr. Mansyur','Jl. Dr. Mansyur No. 51','Dr. Mansyur','Mie Aceh Telur',13000,3.5661,98.6534,'PENDING')`,
        [IDS.fajar, IDS.nadia]
      );
    }

    const banCnt = await client.query('SELECT COUNT(*)::int AS cnt FROM home_banners');
    if (banCnt.rows[0].cnt === 0) {
      await client.query(
        `INSERT INTO home_banners (title, subtitle, cta_label, target_route, bg_color_hex, is_active, sort_order) VALUES
         ('Tantangan 7 Hari Hemat!','Makan sehat di bawah Rp150.000/minggu & raih lencana.','Ikuti','user/achievements','#0A835D',true,1),
         ('Scan Bahan Dapurmu','Foto isi kulkas, langsung dapat ide resep hemat.','Coba Scan','user/scan_guide','#1B2A21',true,2)`
      );
    }

    const chCnt = await client.query('SELECT COUNT(*)::int AS cnt FROM weekly_challenges');
    if (chCnt.rows[0].cnt === 0) {
      await client.query(
        `INSERT INTO weekly_challenges (title, description, target_days, budget_cap_idr, reward_badge_code, is_active) VALUES
         ('7 hari makan sehat di bawah Rp150.000','Catat makanan sehatmu setiap hari tanpa melebihi Rp150.000 dalam seminggu.',7,150000,'JUARA_BUDGET',true),
         ('Masak Sendiri 3x Seminggu','Hemat lebih banyak dengan memasak resep komunitas di kos.',3,75000,'KOKI_KOS',true)`
      );
    }

    const tickCnt = await client.query('SELECT COUNT(*)::int AS cnt FROM support_tickets');
    if (tickCnt.rows[0].cnt === 0) {
      await client.query(
        `INSERT INTO support_tickets (user_id, user_email, subject, message, status) VALUES
         ($1,'fajar@email.com','Harga menu Warung Bu Sri berubah','Halo min, sekarang ayam bakar di Bu Sri sudah Rp16.000 ya.','OPEN'),
         ($2,'nadia@email.com','Gagal upload foto recook','Tadi sempat gagal waktu sinyal kos lemah, sekarang sudah bisa.','RESOLVED')`,
        [IDS.fajar, IDS.nadia]
      );
    }

    const settings = [
      ['hemat_threshold_idr', '10000', 'Batas maksimal harga (Rp) agar menu otomatis mendapat label Hemat'],
      ['monthly_reset_day', '25', 'Tanggal reset otomatis siklus budget bulanan pengguna'],
      ['review_sla_hours', '24', 'Target SLA tinjauan resep baru oleh moderator (jam)'],
      ['stale_price_days', '30', 'Usia survei harga warung (hari) sebelum diberi peringatan perlu pembaruan'],
    ] as const;
    for (const [key, val, desc] of settings) {
      await client.query(
        `INSERT INTO app_settings (key, value_json, description) VALUES ($1,$2::jsonb,$3) ON CONFLICT (key) DO NOTHING`,
        [key, val, desc]
      );
    }

    const auditCnt = await client.query('SELECT COUNT(*)::int AS cnt FROM admin_audit_logs');
    if (auditCnt.rows[0].cnt === 0) {
      await client.query(
        `INSERT INTO admin_audit_logs (admin_id, admin_name, action, entity_type, entity_id, details) VALUES
         ($1,'Super Admin Pangora','SEED_INIT','SYSTEM','pangora-db','{"note":"Inisialisasi database lokal Pangora"}'::jsonb),
         ($2,'Moderator Konten','APPROVE_RECIPE','RECIPE',$3,'{"title":"Tumis Bayam Tempe + Telur Dadar"}'::jsonb)`,
        [IDS.admin, IDS.moderator, IDS.r1]
      );
    }

    await client.query('COMMIT');
    console.log('[seed] Pangora database seeded successfully!');
  } catch (err) {
    await client.query('ROLLBACK');
    throw err;
  } finally {
    client.release();
    await closePool();
  }
}

seed().catch((err) => {
  console.error('[seed] failed:', err);
  process.exit(1);
});
