# Pangora — Android Frontend (Kotlin Jetpack Compose)

Aplikasi mobile **Pangora** (*Makan sehat, nggak harus mahal*) yang diimplementasikan sebagai antarmuka **Frontend-only** berbasis **Kotlin + Jetpack Compose + Material 3**, mengacu penuh pada **Design System & 108 frame High-Fidelity Mobile User** (Section 01–12) dari Figma.

> **Catatan cakupan:** Sesuai kebutuhan, aplikasi ini mengimplementasikan seluruh **12 section Mobile (Guest/Auth, User, dan Kreator)**. Halaman *Admin Web* desktop (1440px) tidak dimasukkan.

## Tech Stack
- **Bahasa & UI:** Kotlin 2.2.10, Jetpack Compose (BOM `2026.02.01`), Material 3
- **Navigasi:** AndroidX Navigation Compose (`2.8.9`)
- **Ikon & Tipografi:** Material Icons Extended, Google Fonts **Poppins** (`Regular` – `ExtraBold`) lokal di `res/font/`
- **Aset:** 17 foto menu asli, logo Pangora (full/mark/wordmark), dan ilustrasi lokal di `res/drawable/` (tanpa URL sementara)
- **Android Adaptation:** Edge-to-edge native (`enableEdgeToEdge()`, `statusBarsPadding()`, `navigationBarsPadding()`)

## Arsitektur Folder (Berdasarkan Role & Fitur)

```text
app/src/main/java/com/pangora/app/
├── MainActivity.kt
├── core/
│   ├── designsystem/
│   │   ├── theme/          # Color.kt, Type.kt, Tokens.kt, Theme.kt
│   │   └── components/     # Brand, Buttons, Inputs, Chips/Badges, Cards, BottomBar, Charts/Dialogs
│   ├── model/              # UserRole, Menu, Budget, Recipe, MealPlan, Profile
│   └── data/               # PangoraMockData.kt & formatter Rupiah
├── navigation/
│   ├── PangoraRoutes.kt    # Seluruh rute Guest, User, dan Creator
│   ├── PangoraAppState.kt  # State frontend terpusat (budget, catatan, scan, rencana makan, favorit, draf)
│   └── PangoraNavGraph.kt  # NavHost, floating bottom bar, toast & bottom sheet global
└── roles/
    ├── guest/
    │   ├── splash/         # Section 01: Splash 1–4, Selamat Datang, Kenalan
    │   ├── auth/           # Section 02: Daftar, Verifikasi OTP, Masuk, Lupa Kata Sandi
    │   └── setup/          # Section 03: Pilih Profil, Budget, Selera, Pengingat, Lokasi, Semua Siap, Tur 1–3
    ├── user/
    │   ├── home/           # Section 04: Beranda, Notifikasi, Pilih Lokasi
    │   ├── search/         # Section 05: Cari, Hasil Cari/Kosong, Filter, Detail Menu, Gizi, Ulasan
    │   ├── warung/         # Section 06: Peta Warung, Detail Warung, Rute (Jalan kaki / Motor)
    │   ├── budget/         # Section 07: Catat Pengeluaran, Pantau Budget, Laporan, Riwayat, Detail, Ubah
    │   ├── scan/           # Section 08: Panduan, Izin Kamera, Scan (Memindai/Terdeteksi/Gagal), Periksa Bahan, Resep, Mode Masak
    │   ├── community/      # Section 09: Hub Resep, Komentar/Balas/Lapor, Kirim Recook, Profil Kreator, Koleksi
    │   ├── mealplan/       # Section 10: Rencana Mingguan/Kosong, Buat Otomatis, Pratinjau, Pilih Menu, Daftar Belanja
    │   └── profile/        # Section 11: Profil, Edit Profil, Preferensi, Favorit, Pencapaian, Bantuan, Pengingat
    └── creator/
        ├── onboarding/     # Section 12.1: Jadi Kreator
        ├── dashboard/      # Section 12.2: Dasbor Kreator
        └── recipe_editor/  # Section 12.3–12.7: Wizard Tulis Resep (Info, Bahan, Langkah, Pratinjau, Terkirim)
```

## Pemetaan Section Figma (108 Frame Mobile)

| Section | Modul Role / Fitur | Cakupan Frame |
| :--- | :--- | :--- |
| **01 Splash & Kenalan** | `roles/guest/splash` | `1.1–1.8` (8 frame) |
| **02 Autentikasi** | `roles/guest/auth` | `2.1–2.4` (4 frame) |
| **03 Atur Awal & Tur** | `roles/guest/setup` | `3.1–3.9`, `3.2b`, `3.5b` (11 frame) |
| **04 Beranda** | `roles/user/home` | `4.1–4.3`, `4.2b` (4 frame) |
| **05 Cari & Detail Menu** | `roles/user/search` | `5.1–5.8`, `5.4b` (9 frame) |
| **06 Warung** | `roles/user/warung` | `6.1–6.3`, `6.3b` (4 frame) |
| **07 Catat & Pantau Budget** | `roles/user/budget` | `7.1–7.10`, `7.3b`, `7.6b`, `7.7b`, `7.7c` (14 frame) |
| **08 Scan Bahan & Masak** | `roles/user/scan` | `8.1–8.14`, `8.5b`, `8.9a–8.9d` (18 frame) |
| **09 Resep & Komunitas** | `roles/user/community` | `9.1–9.7`, `9.2b`, `9.2s`, `9.4b`, `9.4s` (11 frame) |
| **10 Rencana Makan** | `roles/user/mealplan` | `10.1–10.8` (8 frame) |
| **11 Profil & Bantuan** | `roles/user/profile` | `11.1–11.7` (7 frame) |
| **12 Kreator** | `roles/creator/*` | `12.1–12.7`, `12.4s`, `12.4k`, `12.5s` (10 frame) |

## Menjalankan Proyek
1. Buka folder proyek ini di Android Studio.
2. Sinkronkan Gradle dan jalankan konfigurasi `app` pada emulator/perangkat (Android 7.0 / API 24+).
3. Atau bangun lewat terminal:
   ```powershell
   .\gradlew.bat assembleDebug
   ```
   APK debug dihasilkan di `app/build/outputs/apk/debug/app-debug.apk`.
