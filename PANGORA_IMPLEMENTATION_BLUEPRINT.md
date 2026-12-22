# Blueprint Implementasi Teknis Pangora — Android Kotlin (Jetpack Compose) + Backend + Admin Web

Dokumen ini merupakan spesifikasi teknis dan panduan arsitektur (*Engineering Blueprint*) untuk melanjutkan dan menuntaskan pengembangan **Pangora — Aplikasi Rekomendasi Makanan Sehat Sesuai Budget Harian** dari desain Figma ke dalam proyek Android Native **Kotlin + Jetpack Compose** di `C:\Project_Pemob\pangora` (`package com.pangora.app`), lengkap dengan kebutuhan **Backend (BE)**, **Database**, **Panel Admin Web**, dan **API/SDK eksternal**.

> [!IMPORTANT]
> Dokumen ini disesuaikan langsung dengan struktur kode yang **sudah ada** di proyek Anda (`com.pangora.app.core.designsystem` beserta aset font `Poppins` dan `drawable/img_*`), serta memetakan secara utuh **Design System (`0:1`)**, **12 Modul Mobile User (`01`–`12`, 95+ layar)**, dan **Panel Admin Web (`13 Admin Dashboard`, `A0`–`A10`)**.

---

## 1. Status Fondasi Proyek Saat Ini & Stack Kotlin yang Digunakan

### 1.1 Fondasi yang Sudah Tersedia di `C:\Project_Pemob\pangora`
Berdasarkan struktur `app/src/main` saat ini, fondasi tahap awal sudah berjalan dengan sangat baik:
- **Package Utama:** `com.pangora.app`
- **Design System Theme (`core/designsystem/theme/`):** `Color.kt`, `Tokens.kt`, `Type.kt`, `Theme.kt` + font `res/font/poppins_regular.ttf` s.d. `poppins_extrabold.ttf`.
- **Komponen UI Dasar (`core/designsystem/components/`):** `PangoraBrand.kt`, `PangoraButtons.kt`, `PangoraChipsAndBadges.kt`, `PangoraInputs.kt`.
- **Aset Visual (`res/drawable/`):** Logo Pangora, ilustrasi *onboarding* (`img_onboarding_*`), kategori cari (`img_cari_*`), foto menu (`img_menu_*`), profil (`img_profile_*`), dan warung (`img_warung_*`).

### 1.2 Stack Lengkap Ekosistem Pangora (Kotlin Mobile + Backend + Admin Web)

| Lapisan | Teknologi & Library Utama | Fungsi Spesifik di Proyek Pangora |
| :--- | :--- | :--- |
| **Android UI** | **Kotlin 2.x + Jetpack Compose (Material 3)** | Membangun seluruh 95+ layar modul `01`–`12` secara deklaratif di atas `core.designsystem`. |
| **Navigasi Android** | **Navigation Compose (Type-Safe `@Serializable` Routes)** | Mengatur *Auth/Onboarding Graph*, 4 tab *Bottom Pill Nav* (`Beranda`, `Rencana`, `Resep`, `Profil`), serta *Modal Bottom Sheet*. |
| **Arsitektur & DI** | **MVVM / UDF (`ViewModel` + `StateFlow`) + Hilt (`dagger.hilt`)** | Pemisahan bersih antara `Screen` (Compose), `ViewModel`, `Domain UseCase`, dan `Data Repository`. |
| **Networking (FE)** | **Retrofit 2 + OkHttp 4 + Kotlinx Serialization** *(atau `supabase-kt`)* | Komunikasi REST JSON dengan Backend, *Auth Interceptor* lampir JWT otomatis, & *Multipart* upload foto. |
| **Penyimpanan Lokal (FE)** | **Room Database (KSP) + Jetpack DataStore + EncryptedSharedPreferences** | **Room:** *autosave* draf tulis resep 4 langkah (`12.3`–`12.6`), *cache* budget harian, & *checkbox* daftar belanja (`10.8`). **DataStore:** flag onboarding/tur & jadwal pengingat. |
| **Gambar & Kamera (FE)** | **Coil 3 (`coil-compose`) + CameraX (`camera-camera2`, `camera-view`)** | Render gambar URL/lokal hemat memori & *live viewfinder* kamera pemindai bahan (`8.3`–`8.4`). |
| **Lokasi & Peta (FE)** | **Play Services Location + MapLibre Compose / osmdroid** *(atau Google Maps Compose)* | Ambil titik GPS kos/kampus (`3.5`, `4.3`), render pin harga warung (`6.1`), & garis *polyline* rute (`6.3`, `6.3b`). |
| **Notifikasi & Latar (FE)** | **AlarmManager / WorkManager + Firebase Cloud Messaging (FCM)** | Alarm lokal pengingat makan (`06.30`, `12.00`, `18.30`, `20.30` di `11.7`) & push notifikasi tinjauan resep/broadcast admin (`A9`). |
| **Backend API (BE)** | **Node.js (NestJS / Hono)** atau **Kotlin Ktor / Spring Boot** atau **Supabase** | Menyediakan REST API `/api/v1`, autentikasi JWT/OAuth, logika AI Scan Bahan, generator rencana makan, & RBAC Admin. |
| **Database & Geo (BE)** | **PostgreSQL 16 + Ekstensi `PostGIS` + Redis** | `PostGIS` menghitung radius warung terdekat (`ST_DWithin`); `Redis` menangani OTP 6 digit (`2.2`) & *caching*. |
| **Admin Web (`Modul 13`)** | **Next.js (App Router) + Tailwind CSS + shadcn/ui** | Panel desktop `1440×1024` untuk moderasi resep (`A2`–`A3`), laporan komunitas (`A4`), data warung/gizi (`A6`–`A7`), banner (`A8`), & pengaturan (`A10`). |

---

## 2. Arsitektur Sistem & Alur Aplikasi End-to-End

### 2.1 Diagram Arsitektur Clean MVVM Android (Kotlin) ↔ Backend

```mermaid
flowchart TB
    subgraph Android["Android App — Kotlin + Jetpack Compose (com.pangora.app)"]
        UI["Compose Screens & Design System\n(feature/* + core/designsystem)"]
        VM["ViewModels (StateFlow / UiEvent)\nHilt Injected"]
        REPO["Repositories (Single Source of Truth)"]
        LOCAL[("Room DB + DataStore\nDraft Resep, Cache Budget, Token")]
        HW["Android Platform APIs\nCameraX, FusedLocation, AlarmManager, CredentialManager"]
        UI <--> VM
        VM <--> REPO
        UI <--> HW
        REPO <--> LOCAL
    end

    subgraph Server["Backend & Cloud Services"]
        API["Backend REST API (/api/v1)\nAuth, Budget, Scan, MealPlan, Community, Admin"]
        PG[("PostgreSQL + PostGIS\nData Utama & Koordinat Warung")]
        OBJ[("Object Storage / CDN\nFoto Resep, Recook, Avatar, Banner")]
        GEMINI["Gemini 2.5 Flash Vision API\nDeteksi Bahan Makanan"]
        OSRM["OSRM / OpenRouteService\nRute Jalan Kaki & Motor"]
        FCM["Firebase Cloud Messaging\nPush Notification"]
    end

    subgraph Web["Panel Moderator & Admin"]
        ADMIN["Admin Dashboard Web (Next.js)\nLayar A0 - A10"]
    end

    REPO <-->|"Retrofit + OkHttp (HTTPS/JWT)"| API
    ADMIN <-->|"HTTPS + Admin RBAC"| API
    API <--> PG
    API <--> OBJ
    API --> GEMINI
    API --> OSRM
    API --> FCM
    FCM -->|"Push"| Android
```

### 2.2 Struktur Package Kotlin yang Direkomendasikan (`com.pangora.app`)

Melanjutkan struktur `com.pangora.app` yang sudah Anda miliki, susun paket secara modular per *layer* dan *feature* berikut:

```text
app/src/main/java/com/pangora/app/
├── PangoraApplication.kt                  # @HiltAndroidApp
├── MainActivity.kt                        # Single-Activity architecture + NavHost utama
├── core/
│   ├── designsystem/
│   │   ├── theme/                         # [SUDAH ADA] Color.kt, Tokens.kt, Type.kt, Theme.kt
│   │   └── components/                    # [SUDAH ADA] PangoraBrand, PangoraButtons, PangoraChipsAndBadges, PangoraInputs
│   │                                      # [TAMBAHKAN] PangoraTopBar.kt, PangoraBottomPillNav.kt, PangoraCards.kt,
│   │                                      #             PangoraSheets.kt, PangoraDialogs.kt, PangoraCoachMark.kt, PangoraStates.kt
│   ├── network/                           # RetrofitModule, AuthInterceptor, TokenAuthenticator, ApiResult<T>
│   ├── database/                          # PangoraDatabase (Room), Dao (RecipeDraftDao, ShoppingDao, BudgetCacheDao)
│   ├── datastore/                         # UserSessionPreferences (DataStore: onboarding, tour, activeLocation, reminders)
│   ├── notification/                      # MealReminderScheduler (AlarmManager), PangoraFirebaseMessagingService
│   └── navigation/                        # PangoraNavHost.kt, Route.kt (@Serializable destinations)
├── data/
│   ├── remote/                            # ApiService interfaces + DTO (@Serializable)
│   └── repository/                        # Implementasi Repository (AuthRepo, WarungRepo, BudgetRepo, ScanRepo, RecipeRepo, MealPlanRepo)
└── feature/
    ├── onboarding/                        # Modul 01 (Splash 1.1-1.4, Welcome 1.5, Kenalan 1.6-1.8)
    ├── auth/                              # Modul 02 (Register 2.1, VerifyOtp 2.2, Login 2.3, ForgotPassword 2.4)
    ├── setup/                             # Modul 03 (Wizard Profil/Budget/Pantangan/Pengingat/Lokasi 3.1-3.6 + CoachMark 3.7-3.9)
    ├── home/                              # Modul 04 (HomeScreen 4.1, NotificationScreen 4.2/4.2b, LocationPickerSheet 4.3)
    ├── search/                            # Modul 05 (Search 5.1-5.2, FilterSheet 5.3, MenuDetail 5.4/5.4b, Gizi 5.5, Reviews 5.6-5.7)
    ├── warung/                            # Modul 06 (WarungMapScreen 6.1, WarungDetailScreen 6.2, WarungRouteScreen 6.3/6.3b)
    ├── budget/                            # Modul 07 (LogExpense 7.1-7.2, Tracker 7.3-7.4, EditBudget 7.6, History & Alert 7.7-7.10)
    ├── scan/                              # Modul 08 (ScanGuide 8.1, CameraX Scan 8.3-8.4/8.13, CheckIngredients 8.5/8.14,
    │                                      #           MatchedRecipes 8.6, RecipeDetail 8.7, CookModeTimer 8.8-8.10)
    ├── community/                         # Modul 09 (RecipeFeed 9.1, Comments & ReplySheet 9.2, SubmitRecook 9.3,
    │                                      #           CreatorProfile & MessageSheet 9.4, Collections 9.5, ReportSheet 9.6-9.7)
    ├── mealplan/                          # Modul 10 (EmptyPlan 10.1, AutoPlanWizard 10.2-10.4, WeeklyPlan 10.5-10.7, ShoppingList 10.8)
    ├── profile/                           # Modul 11 (ProfileHub 11.1, EditProfile 11.2, Preferences 11.3, Favorites 11.4,
    │                                      #           Achievements 11.5, HelpCenter 11.6, MealReminders 11.7)
    └── creator/                           # Modul 12 (BecomeCreator 12.1, CreatorDashboard 12.2, WriteRecipeWizard 12.3-12.6 + Sheets, Submitted 12.7)
```

---

## 3. Daftar Dependensi `libs.versions.toml` / `build.gradle.kts` yang Dibutuhkan

Tambahkan pustaka standar Android modern berikut secara bertahap sesuai fase pengerjaan:

1. **Navigation & Hilt DI:**
   - `androidx.navigation:navigation-compose:2.8.+`
   - `com.google.dagger:hilt-android:2.52` + `androidx.hilt:hilt-navigation-compose:1.2.+` (gunakan plugin **KSP**, bukan `kapt`, agar kompilasi jauh lebih cepat).
2. **Networking & JSON:**
   - `com.squareup.retrofit2:retrofit:2.11.0`
   - `com.squareup.okhttp3:okhttp:4.12.0` + `logging-interceptor`
   - `org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.+` + `retrofit2-kotlinx-serialization-converter`
3. **Local Database & Storage:**
   - `androidx.room:room-runtime:2.6.+` + `room-ktx` + `room-compiler` (via KSP)
   - `androidx.datastore:datastore-preferences:1.1.+`
   - `androidx.security:security-crypto:1.1.0-alpha06` (menyimpan JWT token dengan aman)
4. **Media, Kamera, Lokasi & Peta:**
   - `io.coil-kt.coil3:coil-compose:3.0.+` + `coil-network-okhttp`
   - `androidx.camera:camera-camera2:1.4.+`, `camera-lifecycle`, `camera-view`
   - `com.google.android.gms:play-services-location:21.3.+`
   - `org.maplibre.compose:maplibre-compose` atau `org.osmdroid:osmdroid-android` *(100% gratis)* atau `com.google.maps.android:maps-compose:6.1.+`
5. **Google Login & Push Notification:**
   - `androidx.credentials:credentials:1.3.+` + `com.google.android.libraries.identity.googleid:googleid:1.1.+`
   - `com.google.firebase:firebase-messaging-ktx`

---

## 4. Rincian Tugas Frontend Android (Kotlin Compose) per Modul Figma (`01`–`12`)

### 4.1 Komponen Design System Tambahan yang Perlu Dilengkapi Dulu
Di dalam `core/designsystem/components/`, lengkapi komponen yang sudah ada (`PangoraBrand`, `PangoraButtons`, `PangoraChipsAndBadges`, `PangoraInputs`) dengan:
- `PangoraBottomPillNav`: *Floating pill navigation bar* (`358×64 dp`, `RoundedCornerShape(32.dp)`) dengan 4 tab (`Beranda`, `Rencana`, `Resep`, `Profil`).
- `PangoraTopBar`: Header dengan tombol kembali bundar (`36.dp`), judul tengah `Poppins SemiBold/Bold`, dan slot aksi kanan (mis. `Simpan draf` pada `12.3`–`12.6`).
- `PangoraCards`: `BudgetSummaryCard`, `MenuRecommendationCard`, `WarungStoreCard`, `RecipeFeedCard`, `MealSlotCard`, `NutritionStatTile`.
- `PangoraSheets & Dialogs`: Pembungkus `ModalBottomSheet` ber-handle atas (`topCornerRadius = 20.dp`) untuk seluruh layar `*.s` / `*.k` (`4.3`, `5.3`, `9.2s`, `9.4s`, `9.6`, `10.6`, `12.4s`, `12.4k`, `12.5s`) serta `PangoraConfirmDialog` (`3.5`, `7.9`, `8.2`).

### 4.2 Pemetaan Teknis Kotlin per Modul Figma

| Modul Figma | Layar | Implementasi Compose, ViewModel, & API Android | Permission & Catatan Penting Android |
| :--- | :--- | :--- | :--- |
| **`01` Splash & Kenalan** | `1.1`–`1.8` | Gunakan `androidx.core:core-splashscreen` + animasi `AnimatedContent` / `animateFloatAsState` untuk transisi Splash `1.1`–`1.4`, dilanjutkan `HorizontalPager` 3 halaman (`1.6`–`1.8`) memakai `R.drawable.img_onboarding_*`. | Simpan `hasSeenOnboarding = true` di `DataStore` saat klik `Mulai`. |
| **`02` Autentikasi** | `2.1`–`2.4` | `AuthViewModel` mengelola validasi email/sandi, komponen OTP 6 kotak (`BasicTextField` tersembunyi + 6 kotak visual + timer `LaunchedEffect` 60 detik), dan login Google via `CredentialManager`. | Simpan `accessToken` & `refreshToken` terenkripsi; pasang `AuthInterceptor` di `OkHttpClient`. |
| **`03` Atur Awal & Tur** | `3.1`–`3.9`, `3.2b`, `3.5b` | Satu `OnboardingSetupViewModel` bersama untuk 6 langkah (`3.1`–`3.6`) dengan *toggle* `Per Hari` vs `Per Bulan` (`3.2b`) dan *fallback* input alamat manual (`3.5b`). Untuk `3.7`–`3.9`, gunakan `Modifier.onGloballyPositioned` pada elemen Beranda untuk menggambar *cutout spotlight* `Canvas` + balon `CoachMark`. | Runtime permission: `ACCESS_FINE_LOCATION` & `POST_NOTIFICATIONS` (Android 13+/API 33+). |
| **`04` Beranda** | `4.1`–`4.3`, `4.2b` | `LazyColumn` dengan *pull-to-refresh* (`PullToRefreshBox`), kartu sisa budget harian, *quick actions*, banner promo, `ModalBottomSheet` `Pilih Lokasi` (`4.3`), dan layar Notifikasi dengan filter tab `Semua` / `Belum Dibaca` (`4.2b`). | Perubahan lokasi aktif di `DataStore` otomatis men-trigger `flatMapLatest` pada *flow* Beranda & Warung. |
| **`05` Cari & Detail Menu** | `5.1`–`5.8`, `5.4b` | Pencarian dengan `debounce(350)` pada `StateFlow`, grid kategori cepat (`R.drawable.img_cari_*`), `FilterSortBottomSheet` (`5.3`), halaman Detail Menu dengan `SegmentedControl` `Beli di Warung` (`5.4`) vs `Masak Sendiri` (`5.4b`), `NutritionBottomSheet/Screen` (`5.5`), daftar & form Ulasan (`5.6`–`5.7`), serta `EmptySearchState` (`5.8`). | Gunakan `PhotoPicker` (`PickVisualMedia`) yang tidak butuh izin *storage* penuh saat melampirkan foto ulasan (`5.7`). |
| **`06` Warung** | `6.1`–`6.3`, `6.3b` | `WarungMapScreen` menampilkan pin kustom harga rata-rata & jarak (`250 m`), kartu *preview* bawah, `WarungDetailScreen` (`6.2` dengan chip `QRIS`, `Halal`, `Terverifikasi`), dan `WarungRouteScreen` menggambar `Polyline` dengan *toggle* `Jalan Kaki` (`6.3`) vs `Motor` (`6.3b`). | Cek GPS aktif menggunakan `SettingsClient` (`LocationSettingsRequest`). |
| **`07` Catat & Pantau Budget** | `7.1`–`7.10`, `7.3b`, `7.6b`, `7.7b/c` | Form catat pengeluaran (`7.1`), konfirmasi (`7.2`), grafik batang & ringkasan `Hari Ini` / `Minggu Ini` (`7.3`/`7.3b`) menggunakan Compose `Canvas` (tanpa library chart berat), laporan bulanan (`7.4`), ubah budget (`7.6`/`7.6b`), filter riwayat `Semua`/`Beli Jadi`/`Masak` (`7.7`), detail & hapus (`7.8`–`7.9`), serta *warning banner/dialog* saat pemakaian $\ge 85\%$ atau melebihi budget (`7.10`). | Simpan entri ke `Room` terlebih dahulu lalu sinkron ke BE sehingga tetap responsif meski sinyal kos lemah. |
| **`08` Scan Bahan & Masak** | `8.1`–`8.14`, `8.5b`, `8.9a..d` | `AndroidView` membungkus `PreviewView` **CameraX**, ambil foto via `ImageCapture`, kecilkan `Bitmap` ke maks `1024px` JPEG (`< 400 KB`), kirim ke BE `/scan/detect`, tampilkan *pill* bahan terdeteksi (`8.4`) atau layar gagal (`8.13`), edit/tambah manual (`8.5`, `8.5b`, `8.14`), daftar resep cocok (`8.6`), detail resep (`8.7`), serta **Mode Masak Langkah 1–4** (`8.9a`–`8.9d`) dengan timer mundur & lanjut otomatis ke catat pengeluaran (`8.10`–`8.12`). | Runtime permission `CAMERA`. Pada `CookModeScreen` (`8.9a`–`8.9d`), aktifkan `DisposableEffect` dengan `window.addFlags(FLAG_KEEP_SCREEN_ON)` agar layar HP tidak mati saat tangan pengguna kotor memasak. |
| **`09` Resep & Komunitas** | `9.1`–`9.7`, `9.2b/s`, `9.4b/s` | Feed komunitas & koleksi (`9.1`), komentar urut `Terbaru`/`Terpopuler` + `ReplyCommentSheet` (`9.2`, `9.2b`, `9.2s`), unggah `Recook` (`9.3` via `PickVisualMedia`), profil kreator publik + tombol `Ikuti`/`Mengikuti` + `SendMessageSheet` (`9.4`, `9.4b`, `9.4s`), folder koleksi (`9.5`), serta `ReportCommentSheet` + `Snackbar/Toast` (`9.6`–`9.7`). | Gunakan **Paging 3 (`paging-compose`)** untuk *infinite scroll* feed resep & komentar. |
| **`10` Rencana Makan** | `10.1`–`10.8` | Layar kosong (`10.1`), form 5 seksi `Buat Rencana Otomatis` (`10.2`), animasi *checklist* penyusunan (`10.3`), pratinjau + tukar menu (`10.4`), kalender mingguan 7 `DayChip` + 3 `MealSlot` (`10.5`, `10.7`), `PickMealBottomSheet` (`10.6`), dan `ShoppingListScreen` (`10.8`) lengkap tombol `Bagikan Daftar`. | Gunakan Android `Intent.ACTION_SEND` (`text/plain`) pada `10.8` untuk membagikan daftar belanja terformat rapi langsung ke WhatsApp/catatan. |
| **`11` Profil & Bantuan** | `11.1`–`11.7` | Hub profil + 3 kartu statistik + kartu `Dasbor Kreator` (`11.1`), Edit Profil (`11.2`), Preferensi Makan (`11.3`), tab Favorit 3 kategori (`11.4`), Streak + Tantangan Mingguan + Grid 6 Lencana (`11.5`), Pusat Bantuan dengan pencarian & akordion `AnimatedVisibility` FAQ + kirim tiket (`11.6`), serta `Pengingat Makan` (`11.7`). | Jadwalkan alarm harian di `AlarmManager` + daftarkan `BOOT_COMPLETED` `BroadcastReceiver` agar pengingat makan tetap aktif setelah HP di-restart. |
| **`12` Kreator** | `12.1`–`12.7`, `12.4s/k`, `12.5s` | Onboarding Kreator + *checkbox* persetujuan panduan (`12.1`), Dasbor Kreator + grafik batang 7 hari + FAB `+ Tulis Resep` (`12.2`), **Wizard 4 Langkah Tulis Resep** (`12.3` Info, `12.4` Bahan + `AddIngredientSheet 12.4s` + `AddGroupSheet 12.4k` + kalkulator harga/porsi *live*, `12.5` Langkah + `AddStepSheet 12.5s`, `12.6` Pratinjau & Checklist `4/4`), serta layar `Resepmu sedang ditinjau` (`12.7`). | Simpan setiap perubahan field wizard ke tabel `recipe_drafts` di **Room** secara otomatis (*autosave*) dan dukung tombol `Simpan draf` di kanan atas. |

---

## 5. Arsitektur Backend (BE), Skema Database, & Kontrak API

### 5.1 Skema Database Inti (PostgreSQL + PostGIS)

```mermaid
erDiagram
    USERS ||--o| USER_PREFERENCES : "memiliki"
    USERS ||--o{ USER_LOCATIONS : "menyimpan"
    USERS ||--o{ BUDGET_CONFIGS : "mengatur"
    USERS ||--o{ EXPENSE_LOGS : "mencatat"
    USERS ||--o{ RECIPES : "menulis"
    USERS ||--o{ MEAL_PLANS : "menyusun"
    USERS ||--o{ USER_BADGES : "meraih"

    WARUNGS ||--o{ WARUNG_MENUS : "menyediakan"
    WARUNGS ||--o{ REVIEWS : "diulas"

    RECIPES ||--o{ RECIPE_INGREDIENT_GROUPS : "terdiri dari"
    RECIPE_INGREDIENT_GROUPS ||--o{ RECIPE_INGREDIENTS : "memuat"
    INGREDIENTS ||--o{ RECIPE_INGREDIENTS : "acuan gizi & harga"
    RECIPES ||--o{ RECIPE_STEPS : "memiliki langkah"
    RECIPES ||--o{ RECOOKS : "di-recook"
    RECIPES ||--o{ COMMENTS : "dikomentari"

    MEAL_PLANS ||--o{ MEAL_PLAN_SLOTS : "jadwal makan"
    MEAL_PLANS ||--o{ SHOPPING_LIST_ITEMS : "daftar belanja"

    USERS {
        uuid id PK
        string full_name
        string email UK
        string password_hash
        string avatar_url
        string role "USER | CREATOR | MODERATOR | DATA_ADMIN | SUPER_ADMIN"
        string account_status "ACTIVE | WARNED | BLOCKED"
        boolean is_creator
        timestamp created_at
    }

    USER_PREFERENCES {
        uuid user_id PK
        string profile_type "ANAK_KOS | KELUARGA"
        jsonb restrictions "halal, vegetarian, no_seafood, dll"
        jsonb allergies "udang, kacang, susu, telur, gluten"
        string spice_level "NONE | MILD | HOT"
        jsonb reminder_schedule
    }

    WARUNGS {
        uuid id PK
        string name
        string address
        string area_tag "Pintu 1-4 USU, Padang Bulan, Dr. Mansyur, Setiabudi"
        geography location "PostGIS Point(lng, lat)"
        string open_time
        string close_time
        boolean accepts_qris
        boolean is_halal
        string verification_status "PENDING | VERIFIED"
        timestamp last_price_survey_at
    }

    WARUNG_MENUS {
        uuid id PK
        uuid warung_id FK
        uuid linked_recipe_id FK
        string name
        int price_idr
        string category
        int calories_kcal
        float protein_g
        string photo_url
        timestamp price_updated_at
    }

    INGREDIENTS {
        uuid id PK
        string name UK
        string category "SAYUR | LAUK | BUMBU | POKOK"
        string default_unit
        int avg_price_idr
        int calories_per_100g
        float protein_per_100g
    }

    RECIPES {
        uuid id PK
        uuid author_id FK
        string title
        string short_story
        string cover_photo_url
        int servings
        int cook_time_minutes
        string cook_tool "STOVE | RICE_COOKER | NO_COOK"
        int estimated_cost_per_serving
        int calories_per_serving
        float protein_per_serving
        string status "DRAFT | IN_REVIEW | PUBLISHED | REJECTED"
        string rejection_reason
    }

    EXPENSE_LOGS {
        uuid id PK
        uuid user_id FK
        date spent_date
        string meal_slot "SARAPAN | SIANG | MALAM | CAMILAN"
        string source_type "BELI_JADI | MASAK_SENDIRI"
        string item_title
        int amount_idr
    }
```

### 5.2 Logika Bisnis Utama yang Wajib Ditangani Backend

1. **Keamanan Pemindaian Bahan AI (`POST /api/v1/scan/detect`):**
   - Aplikasi Kotlin **tidak boleh** menyimpan API Key Gemini langsung di dalam APK (mudah di-*reverse engineer*). Aplikasi Android mengirim foto terkompresi ke Backend, lalu Backend memanggil **Gemini 2.5 Flash Vision** dengan *Structured JSON Schema* dan mencocokkan hasilnya ke tabel `ingredients`.
   - Skor kecocokan resep (`POST /api/v1/scan/match-recipes`) menggabungkan persentase bahan yang sudah dimiliki dengan kecukupan sisa budget harian untuk membeli bahan yang kurang:
   $$\text{Score} = 0.65 \times \left(\frac{|I_{\text{dimiliki}} \cap I_{\text{resep}}|}{|I_{\text{resep}}|}\right) + 0.35 \times \max\left(0, 1 - \frac{\text{BiayaBahanKurang}}{\text{SisaBudgetHarian}}\right)$$

2. **Query Geospasial Warung Hemat (`GET /api/v1/warungs/nearby`):**
   - Menggunakan fungsi PostGIS `ST_DWithin(w.location, ST_MakePoint(:lng, :lat)::geography, :radiusMeters)` dan `ST_Distance` untuk mengembalikan jarak akurat dalam meter (`250 m`, `400 m`) serta jumlah menu di warung tersebut yang harganya $\le$ sisa budget makan pengguna saat ini.

3. **Generator Rencana Makan Otomatis 3–14 Hari (`POST /api/v1/meal-plans/generate`):**
   - Membagi budget harian ke slot makan aktif, memfilter pantangan & alergi pengguna, memprioritaskan stok bahan dapur (`Telur, Tempe, Bayam`), menerapkan aturan `Hindari menu yang sama` (jendela 3 hari) & `Masak sekalian banyak` (*batch cook* malam → siang besok), lalu menjumlahkan seluruh bahan yang perlu dibeli ke dalam `shopping_list_items` per kategori (`10.8`).

4. **Moderasi Admin, Koreksi Gizi, & Audit Log (`Modul 13 Admin Web`):**
   - Tabel tambahan untuk mendukung 101 layar Admin Web: `moderation_reports` (`Komentar`, `Recook`, `Ulasan`), `warung_proposals` (usulan warung/harga baru), `home_banners`, `weekly_challenges`, `support_tickets`, `broadcast_notifications`, `app_settings` (`hemat_threshold_idr = 10000`, `monthly_reset_day = 25`, `review_sla_hours = 24`, `stale_price_days = 30`), dan `admin_audit_logs`.

### 5.3 Ringkasan Kontrak Endpoint REST API (`/api/v1`)

| Kelompok | Endpoint Utama | Pemetaan Modul Figma |
| :--- | :--- | :--- |
| **Auth** | `POST /auth/register`, `POST /auth/verify-otp`, `POST /auth/login`, `POST /auth/google`, `POST /auth/forgot-password`, `POST /auth/refresh` | `02 Autentikasi` & `A0 Masuk Admin` |
| **Profil & Setup** | `PUT /me/onboarding`, `GET /me`, `PATCH /me/profile`, `PUT /me/preferences`, `PUT /me/locations` | `03 Atur Awal`, `04.3 Pilih Lokasi`, `11.1`–`11.3` |
| **Beranda & Menu** | `GET /home`, `GET /menus/search`, `GET /menus/{id}`, `GET /menus/{id}/reviews`, `POST /menus/{id}/reviews` | `04 Beranda`, `05 Cari & Detail Menu` |
| **Warung & Rute** | `GET /warungs/nearby`, `GET /warungs/{id}`, `GET /warungs/{id}/route`, `POST /warungs/proposals` | `06 Warung` (`6.1`–`6.3b`) & `A6` |
| **Budget** | `GET /budget/summary`, `PUT /budget/config`, `POST /expenses`, `GET /expenses`, `GET /expenses/{id}`, `DELETE /expenses/{id}` | `07 Catat & Pantau Budget` & `8.11`–`8.12` |
| **Scan Bahan** | `POST /scan/detect`, `POST /scan/match-recipes`, `GET /ingredients` | `08 Scan Bahan & Masak` |
| **Kreator & Resep** | `POST /creator/activate`, `GET /creator/dashboard`, `POST /recipes`, `PATCH /recipes/{id}`, `POST /recipes/{id}/submit` | `12 Kreator` (`12.1`–`12.7`) |
| **Komunitas** | `GET /recipes/feed`, `GET /recipes/{id}`, `GET /recipes/{id}/comments`, `POST /comments`, `POST /recipes/{id}/recooks`, `POST /users/{id}/follow`, `POST /messages`, `POST /reports`, `CRUD /collections`, `POST /favorites/toggle` | `09 Resep & Komunitas`, `11.4 Favorit` |
| **Rencana Makan** | `POST /meal-plans/generate`, `GET /meal-plans/active`, `PATCH /meal-plans/{id}/slots/{slotId}`, `POST /meal-plans/{id}/activate`, `PATCH /shopping-list/{itemId}` | `10 Rencana Makan` (`10.1`–`10.8`) |
| **Gamifikasi & Bantuan** | `GET /achievements`, `GET /help/articles`, `POST /help/tickets`, `GET /notifications`, `PATCH /notifications/read-all` | `04.2 Notifikasi`, `11.5`–`11.7` |
| **Admin RBAC** | `/admin/overview`, `/admin/recipes/*`, `/admin/reports/*`, `/admin/users/*`, `/admin/warungs/*`, `/admin/ingredients/*`, `/admin/banners/*`, `/admin/challenges/*`, `/admin/notifications/*`, `/admin/tickets/*`, `/admin/settings`, `/admin/audit-logs` | `13 Admin Dashboard (A1 - A10)` |

---

## 6. Daftar Lengkap Tools & API Pihak Ketiga (Beserta Opsi Gratis Mahasiswa)

> [!TIP]
> Seluruh layanan eksternal berikut memiliki **kuota gratis (Free Tier)** yang cukup untuk pengembangan, pengujian pengguna (*Maze/APK*), hingga demo akhir tanpa biaya langganan wajib.

| Kategori | Tool / API yang Dipakai | Keterangan Free Tier & Integrasi di Kotlin / BE |
| :--- | :--- | :--- |
| **Vision AI (Scan Bahan)** | **Google Gemini 2.5 Flash API** (Google AI Studio) | **Gratis** di AI Studio; sangat akurat mengenali bahan masakan Indonesia (*bayam, tempe, telur, cabai, tahu*) dalam format JSON terstruktur. Dipanggil dari Backend. |
| **Peta Android** | **MapLibre Compose / osmdroid** + **OpenFreeMap** *(atau Google Maps SDK)* | **100% Gratis** tanpa kartu kredit untuk render peta kampus USU & sekitarnya di Android Kotlin. |
| **Routing Jalan & Motor** | **OpenRouteService API** atau **OSRM** | **Gratis** menghasilkan koordinat *polyline*, jarak meter, dan estimasi menit jalan kaki (`6.3`) maupun motor (`6.3b`). |
| **Geocoding Lokasi** | **Nominatim / Photon OSM** | **Gratis** mengubah titik koordinat GPS menjadi nama jalan/kos (`3.5`, `4.3`). |
| **Database & PostGIS** | **Supabase** atau **Neon.tech** | **Gratis** PostgreSQL terkelola dengan ekstensi `PostGIS` siap pakai. *(Catatan: jika ingin pengembangan sangat cepat, Anda bahkan bisa memakai **Supabase + `supabase-kt`** langsung di Kotlin + Edge Functions untuk AI Scan & Meal Plan!).* |
| **Storage Gambar** | **Cloudflare R2** atau **Supabase Storage** | **Gratis** untuk menyimpan foto sampul resep (`maks 5 MB` sesuai `12.3`), foto langkah, recook, avatar, dan banner. |
| **OTP Email** | **Resend** / **Brevo SMTP** / **Supabase Auth** | **Gratis** hingga 3.000 email/bulan untuk kode verifikasi 6 digit (`2.2`). |
| **Social Login** | **Google Identity + Android Credential Manager** | **100% Gratis** (konfigurasi SHA-1 debug/release Android di Google Cloud Console). |
| **Push Notification** | **Firebase Cloud Messaging (FCM)** | **100% Gratis** (`google-services.json` di folder `app/`). |
| **Dataset Gizi Awal** | **TKPI Kemenkes RI (CSV Seed)** | Dataset gizi bahan pangan lokal Indonesia untuk mengisi awal tabel `ingredients`. |

---

## 7. Roadmap Pengerjaan 6 Fase untuk Tim 3 Orang

| Fase | Target Utama | Tugas Android Kotlin (`C:\Project_Pemob\pangora`) | Tugas Backend, Database & Admin Web |
| :---: | :--- | :--- | :--- |
| **Fase 1** | **Lengkapi UI Kit & Kerangka Navigasi** | Lengkapi komponen `core/designsystem/components/` (`TopBar`, `BottomPillNav`, `Cards`, `Sheets`, `Dialogs`), pasang **Hilt**, **Navigation Compose**, **Retrofit**, **Room**, dan **DataStore**. | Setup PostgreSQL + `PostGIS`, migrasi seluruh tabel ERD, *seed* data bahan TKPI + 10 warung & menu sekitar kampus USU, setup Storage bucket. |
| **Fase 2** | **Onboarding, Auth & Setup Awal (`01`–`03`)** | Bangun layar `01 Splash & Kenalan`, `02 Autentikasi` (OTP + Credential Manager Google), `03 Atur Awal` + *overlay* `Coach Mark` (`3.7`–`3.9`), serta `11.1`–`11.3` Profil. | Buat endpoint Auth JWT + OTP Email, Google token verification, serta endpoint simpan/ambil profil, preferensi makan, dan lokasi pengguna. |
| **Fase 3** | **Beranda, Cari Menu, Warung & Budget (`04`–`07`)** | Bangun `04 Beranda & Sheet Pilih Lokasi`, `05 Cari, Filter & Detail Menu`, `06 Peta & Rute Warung`, serta `07 Catat & Pantau Budget` (grafik Canvas + warning budget). | Buat endpoint rekomendasi Beranda sesuai sisa budget, pencarian & filter menu, query radius PostGIS warung + proxy rute OSRM, serta kalkulasi pengeluaran harian/mingguan/bulanan. |
| **Fase 4** | **Scan Bahan CameraX & Mode Masak (`08`)** | Integrasi **CameraX** (`8.1`–`8.5`, `8.13`–`8.14`), daftar `Resep dari Bahanmu` (`8.6`), `Detail Resep` (`8.7`), dan `Mode Masak + Timer + Keep Screen On` (`8.8`–`8.12`). | Integrasi **Gemini 2.5 Flash Vision API** pada `/scan/detect`, *fuzzy matching* ke tabel `ingredients`, serta algoritma skor kecocokan resep `/scan/match-recipes`. |
| **Fase 5** | **Rencana Makan, Studio Kreator & Komunitas (`09`–`12`)** | Bangun `10 Rencana Makan & Share Daftar Belanja`, `12 Studio Kreator` (autosave draf 4 langkah di Room), `09 Komunitas` (Paging 3 feed, komentar, recook, koleksi, laporan), & `11.4`–`11.7` (AlarmManager pengingat). | Bangun algoritma generator rencana makan 7 hari + agregasi daftar belanja, endpoint CRUD draf & submit resep kreator, komentar, recook, follow, DM, gamifikasi streak/lencana, & FAQ/tiket. |
| **Fase 6** | **Admin Web (`13`), Integrasi Penuh & Rilis APK** | Uji end-to-end (resep dikirim dari HP `12.7` → disetujui di Admin `A3` → muncul di Komunitas HP `9.1` + dapat push FCM `4.2`), rapikan performa & *build signed APK/AAB*. | Bangun halaman Admin Web Next.js (`A0`–`A10`), endpoint RBAC (`Super Admin`, `Moderator`, `Admin Data`), audit log, serta *broadcast* push FCM. |
