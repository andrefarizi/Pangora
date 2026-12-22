# 🥗 Pangora — Aplikasi Perencana Makan Sehat & Hemat

Aplikasi mobile Android berbasis **Kotlin & Jetpack Compose** terintegrasi penuh dengan **Backend REST API (Node.js + Express + TypeScript)**, **PostgreSQL 18**, dan **Panel Admin Web (Next.js 15)** untuk membantu pengguna makan sehat sesuai budget harian.
Dipakai oleh 4 role: **Guest**, **User (Pengguna Harian)**, **Kreator Resep**, dan **Admin / Moderator**.
Mengimplementasikan seluruh **108 frame High-Fidelity Mobile User** (Section 01–12) dari Figma serta **Panel Admin Web (`A0–A10`)** dengan autentikasi JWT + Refresh Token, OTP 4 digit, penyimpanan lokal offline-first, dan integrasi hardware Android.
Seluruh **104 ikon Lucide SVG** dan **67 aset gambar/ilustrasi** diambil langsung dari Figma dengan font **Poppins** lokal.
Responsif dan kompatibel untuk berbagai jenis serta ukuran ponsel Android (`minSdk 24` ke atas, navigasi gesture maupun 3 tombol).

## 🛠️ Tech Stack

| Kategori | Teknologi | Kegunaan di Proyek |
| :--- | :--- | :--- |
| Mobile Framework & Bahasa | Kotlin `2.2.10` & Jetpack Compose (BOM `2026.02.01`, Material 3) | • Antarmuka dan logika frontend untuk Guest, User, dan Kreator<br>• State management terpusat (`PangoraAppState`) terhubung live ke Backend API |
| Build System & Android SDK | AGP `9.3.3`, Gradle Kotlin DSL & JVM `11` | • Konfigurasi proyek Android (`minSdk 24`, `compileSdk / targetSdk 37`)<br>• Mendukung berbagai ukuran layar, kepadatan piksel, dan mode navigasi HP Android |
| Navigasi & System UI | Navigation Compose (`2.8.9`), Activity Compose & `WindowCompat` | • Pengelolaan seluruh rute Guest, User, dan Kreator (`PangoraRoutes` & `PangoraNavGraph`)<br>• Floating bottom bar 4 tab utama (Beranda, Rencana, Resep, Profil)<br>• Kontras status/navigation bar dinamis, `imePadding`, & ikon launcher adaptif |
| Networking & Keamanan | Retrofit `2.11`, OkHttp `4.12`, Kotlinx Serialization `1.8` & Keystore AES-GCM | • Komunikasi REST JSON ke `/api/v1` dengan `AuthInterceptor` & auto-refresh JWT<br>• Penyimpanan token terenkripsi (`TokenVault`) berbasis Android Keystore |
| Penyimpanan Lokal | Jetpack DataStore (`1.1.2`) & SQLite (`PangoraLocalDatabase`) | • DataStore menyimpan status onboarding, lokasi aktif, dan pengaturan pengingat<br>• SQLite menangani *autosave* draf resep kreator, cache pengeluaran, dan checklist belanja |
| Hardware & Intent Android | CameraX `1.4.2`, Play Services Location, `AlarmManager` & Share/Maps Intent | • *Live viewfinder*, flash/torch, dan kompresi foto JPEG pada Scan Bahan<br>• Koordinat GPS pengguna untuk jarak warung & rute OSRM<br>• Pengingat makan harian (`BootReminderReceiver`), `FLAG_KEEP_SCREEN_ON` Mode Masak, `Intent.ACTION_SEND` daftar belanja, & `geo:` Google Maps |
| Backend REST API | Node.js `22`, Express `4`, TypeScript `5.7`, Zod & Multer | • Endpoint `/api/v1` lengkap: Auth JWT/OTP, Profil, Beranda, Menu, Warung/Rute, Budget, Scan Bahan, Kreator, Komunitas, Rencana Makan, Notifikasi, & Admin RBAC<br>• Keamanan `helmet`, `cors`, `bcryptjs`, upload gambar `maks 5 MB`, dan `admin_audit_logs` |
| Database & Geospasial | PostgreSQL `18` (`pg`) & fungsi SQL Haversine | • Skema relasional lengkap + seed 30 bahan pangan **TKPI Kemenkes RI** & 10 warung sekitar Kampus USU Medan<br>• Perhitungan jarak akurat (`pangora_distance_meters`) untuk filter warung terdekat |
| AI Vision & Routing | **Gemini 2.5 Flash Vision API** & **OSRM** *(dengan fallback cerdas)* | • Deteksi bahan makanan dari foto di sisi server (`/scan/detect`) & formula kecocokan resep `65% bahan + 35% kecukupan budget`<br>• Rute jalan kaki & motor melalui OSRM dengan fallback lokal Haversine saat offline |
| Panel Admin Web | **Next.js `15` (App Router)**, React `19`, Tailwind CSS & Lucide | • Dashboard desktop `A0–A10`: ringkasan KPI, moderasi resep, laporan komunitas, kelola pengguna, warung & usulan, bahan TKPI, banner, broadcast notifikasi, tiket, & audit log |
| Desain, Ikon & Media | Figma, 104 Lucide VectorDrawable, 67 PNG Lokal & Coil `3.1` | • Font **Poppins** lokal (`Regular`–`ExtraBold`), foto menu, langkah masak (`img_cooking_step_1..4`), dan peta dasar lokal |
| Pengujian | Smoke Test Backend (`tsx`), JUnit `4.13.2` & Android Emulator | • 19 smoke tests API end-to-end (Auth, Warung, Route, Budget, Scan, Meal Plan, Creator → Admin Approve → Notification)<br>• Unit test deserialisasi & mapper Android serta verifikasi live di emulator `Pixel_8` |

## 👥 User Requirements per Role

### 1. 👋 Guest (Pengunjung & Atur Awal)

| Fitur | Deskripsi |
| :--- | :--- |
| Splash & Kenalan (`1.1–1.8`) | • Animasi splash 4 tahap (logo mark, wordmark, tagline) dengan auto-restore sesi JWT<br>• Layar selamat datang & 3 slide kenalan (Budget, Scan Bahan, Rencana Makan) sesuai Figma |
| Autentikasi & OTP (`2.1–2.4`) | • Pendaftaran akun baru ke `POST /api/v1/auth/register` dengan OTP 4 digit (termasuk `devOtp` pada mode pengembangan)<br>• Masuk (`POST /api/v1/auth/login`), refresh token otomatis, dan lupa kata sandi |
| Atur Awal & Tur Beranda (`3.1–3.9`) | • Simpan profil (`Anak Kos`/`Keluarga`), budget harian/bulanan, pantangan/alergi, pengingat makan, dan lokasi ke `PUT /api/v1/me/onboarding`<br>• Ringkasan pengaturan awal dan opsi Tur Beranda 3 langkah |

### 2. 🍽️ User (Pengguna Harian)

| Fitur | Deskripsi |
| :--- | :--- |
| Beranda, Lokasi & Notifikasi (`4.1–4.3`) | • Data live `/api/v1/home`: sisa budget, rekomendasi menu, warung terdekat, banner, dan notifikasi<br>• Pemilih lokasi tersimpan & GPS perangkat (`LocationHelper`) |
| Cari Menu, Info Gizi & Ulasan (`5.1–5.8`) | • Pencarian & filter menu (`GET /api/v1/menus/search`), detail mode `Beli Jadi` / `Masak Sendiri`, grafik donat makronutrisi, dan kirim ulasan |
| Peta Warung, Detail & Rute (`6.1–6.3b`) | • Warung sekitar Kampus USU dari `GET /api/v1/warungs/nearby` berdasarkan jarak Haversine<br>• Rute `Jalan kaki` & `Motor` (OSRM + fallback) dan tombol buka langsung di Google Maps (`geo:`) |
| Catat & Pantau Budget (`7.1–7.10`) | • Tambah/hapus pengeluaran tersinkron ke PostgreSQL & cache SQLite lokal<br>• Ringkasan `Hari ini`, `Minggu ini`, `Bulan ini`, peringatan `≥85%`, dan ubah alokasi budget |
| Scan Bahan CameraX & Mode Masak (`8.1–8.14`) | • Kamera live **CameraX** + flash/torch + upload JPEG terkompresi ke `/api/v1/scan/detect`<br>• Pencocokan resep berbasis formula `65/35` (`/api/v1/scan/match-recipes`)<br>• Mode masak 4 langkah dengan timer gelap `#1B2A21` & layar tetap menyala (`FLAG_KEEP_SCREEN_ON`) |
| Resep Komunitas & Koleksi (`9.1–9.7`) | • Feed resep publik, komentar & like, kirim foto recook, profil kreator (`Ikuti`), laporan konten, favorit, dan koleksi |
| Rencana Makan & Daftar Belanja (`10.1–10.8`) | • Generator rencana makan otomatis 3–14 hari (`POST /api/v1/meal-plans/generate`)<br>• Daftar belanja per kategori dengan checklist persisten & tombol **Bagikan Daftar** (`Intent.ACTION_SEND`) |
| Profil, Pencapaian & Bantuan (`11.1–11.7`) | • Edit profil, preferensi makan, favorit, streak & lencana, kirim tiket bantuan (`/api/v1/help/tickets`), dan pengingat makan `AlarmManager` |

### 3. 👨‍🍳 Kreator Resep

| Fitur | Deskripsi |
| :--- | :--- |
| Aktivasi & Dasbor Kreator (`12.1–12.2`) | • Aktivasi role Kreator (`POST /api/v1/creator/activate`) & metrik performa resep |
| Wizard Tulis Resep 4 Langkah (`12.3–12.7`) | • *Autosave* draf otomatis ke tabel SQLite lokal `recipe_drafts`<br>• Kirim draf ke `POST /api/v1/recipes` dan ajukan tinjauan moderator (`POST /api/v1/recipes/:id/submit`) |

### 4. 🛡️ Admin & Moderator (Admin Web `A0–A10`)

| Fitur | Deskripsi |
| :--- | :--- |
| Masuk & Ringkasan (`A0–A1`) | • Login RBAC (`SUPER_ADMIN`, `MODERATOR`, `DATA_ADMIN`) & KPI real-time, grafik 7 hari, antrean prioritas, serta log audit |
| Moderasi Resep & Laporan (`A2–A4`) | • Tinjau antrean resep `IN_REVIEW`, koreksi biaya/kalori/protein, setujui (`PUBLISHED` + notifikasi ke kreator) atau tolak dengan alasan<br>• Tindak lanjuti laporan komentar/recook/ulasan dan sembunyikan konten melanggar |
| Pengguna, Warung & Bahan TKPI (`A5–A7`) | • Kelola status pengguna (`ACTIVE`/`WARNED`/`BLOCKED`), warung & tanda harga usang `>30 hari`, setujui usulan warung baru, serta CRUD bahan **TKPI** |
| Banner, Broadcast, Tiket & Pengaturan (`A8–A10`) | • Kelola banner beranda & tantangan mingguan, kirim broadcast notifikasi ke seluruh HP pengguna, tanggapi tiket bantuan, ubah `app_settings`, & lihat audit log |

## 🚀 Cara Menjalankan Proyek

### 1. Backend API & Database (`backend/`)
```powershell
cd backend
npm install
Copy-Item .env.example .env   # Sesuaikan DATABASE_URL & opsional GEMINI_API_KEY
npm run db:setup              # Jalankan migrasi PostgreSQL + seed TKPI & warung USU
npm run dev                   # Server aktif di http://0.0.0.0:3000/api/v1
npm test                      # Jalankan 19 smoke tests API
```

### 2. Panel Admin Web (`admin-web/`)
```powershell
cd admin-web
npm install
npm run dev                   # Panel aktif di http://localhost:3001
```

### 3. Aplikasi Android (`app/`)
- Buka proyek di Android Studio atau jalankan `.\gradlew.bat assembleDebug testDebugUnitTest`.
- Secara default debug build terhubung ke Backend lokal melalui `http://10.0.2.2:3000/api/v1/` (dengan fallback otomatis ke `127.0.0.1` jika memakai `adb reverse tcp:3000 tcp:3000` pada emulator `Pixel_8` maupun HP Android fisik via USB; dapat juga diubah via `API_BASE_URL` di `local.properties`).
- **Akun demo lokal:**
  - User / Kreator (Android): `raka@email.com` / `pangora123`
  - Super Admin (Web): `admin@pangora.id` / `admin123`
  - Moderator (Web): `mod@pangora.id` / `mod123`
  - Admin Data & Gizi (Web): `data@pangora.id` / `data123`
