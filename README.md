# 🥗 Pangora — Aplikasi Perencana Makan Sehat & Hemat

Aplikasi mobile Android berbasis **Kotlin & Jetpack Compose** untuk membantu pengguna makan sehat sesuai budget harian.
Dipakai oleh 3 role: **Guest**, **User (Pengguna Harian)**, dan **Kreator Resep**.
Mengimplementasikan seluruh **108 frame High-Fidelity Mobile User** (Section 01–12) dari Figma (*Admin Web* desktop tidak dimasukkan).
Saat ini berjalan sebagai **Frontend-only interaktif** dengan state terpusat lokal (`PangoraAppState` & `PangoraMockData`) tanpa backend.
Seluruh **104 ikon Lucide SVG** dan **67 aset gambar/ilustrasi** diambil langsung dari Figma dengan font **Poppins** lokal.
Responsif dan kompatibel untuk berbagai jenis serta ukuran ponsel Android (`minSdk 24` ke atas, navigasi gesture maupun 3 tombol).

## 🛠️ Tech Stack

| Kategori | Teknologi | Kegunaan di Proyek |
| :--- | :--- | :--- |
| Mobile Framework & Bahasa | Kotlin `2.2.10` & Jetpack Compose (BOM `2026.02.01`, Material 3) | • Antarmuka dan logika frontend untuk 3 role<br>• State management terpusat (`PangoraAppState` dengan `mutableStateOf`) |
| Build System & Android SDK | AGP `9.3.3`, Gradle Kotlin DSL & JVM `11` | • Konfigurasi proyek Android (`minSdk 24`, `compileSdk / targetSdk 37`)<br>• Mendukung berbagai ukuran layar, kepadatan piksel, dan mode navigasi HP Android |
| Navigasi | AndroidX Navigation Compose (`2.8.9`) | • Pengelolaan seluruh rute Guest, User, dan Kreator (`PangoraRoutes` & `PangoraNavGraph`)<br>• Floating bottom bar 4 tab utama (Beranda, Rencana, Resep, Profil) |
| Edge-to-Edge & System UI | AndroidX Activity Compose (`1.8.0`) & `WindowCompat` | • Kontras ikon status bar & navigation bar dinamis (terang/gelap per layar)<br>• Adaptasi `statusBarsPadding`, `navigationBarsPadding`, dan `imePadding` untuk keyboard<br>• Splash screen API 31+ (`values-v31/themes.xml`) & ikon launcher adaptif |
| Data & State Frontend | `PangoraMockData` & `PangoraAppState` | • Simulasi data menu, warung, budget, pengeluaran, resep, rencana makan, dan notifikasi<br>• Mendukung alur interaktif lokal (tambah/hapus catatan, favorit, bookmark, filter, draf resep) |
| Visualisasi & Grafik | Compose `Canvas` & Material 3 | • Grafik donat makronutrisi 3 segmen (`PangoraMacroDonutChart`)<br>• Cincin progres budget (`PangoraBudgetRing`) & bar chart mingguan (`PangoraWeeklyBarChart`)<br>• Overlay rute peta berbentuk L & bingkai pemindai bahan |
| Ikon & Aset Figma | 104 Lucide VectorDrawable & 67 Aset PNG Lokal | • Seluruh ikon UI terkonversi ke `res/drawable/ic_lucide_*.xml` melalui `PangoraIcons`<br>• Foto menu, foto langkah masak (`img_cooking_step_1..4`), peta dasar (`img_peta_dasar`), logo transparan, dan ilustrasi lokal tanpa URL sementara |
| Desain & Tipografi | Figma Design System & Font **Poppins** | • Acuan warna, spacing, radius, dan seluruh komponen `core/designsystem/`<br>• Font Poppins lokal (`Regular`–`ExtraBold`) di `res/font/` |
| Pengujian | JUnit (`4.13.2`) & Compose UI Test | • Build & verifikasi unit test (`assembleDebug` & `testDebugUnitTest`)<br>• Uji runtime & tangkapan layar pada emulator Android |

## 👥 User Requirements per Role

### 1. 👋 Guest (Pengunjung & Atur Awal)

| Fitur | Deskripsi |
| :--- | :--- |
| Splash & Kenalan (`1.1–1.8`) | • Animasi splash 4 tahap (logo mark, wordmark, tagline) dengan tombol ketuk lewati<br>• Layar selamat datang dengan ilustrasi dan floating chips Figma<br>• 3 slide kenalan (Budget, Scan Bahan, Rencana Makan) lengkap dengan kartu alur 3 langkah, indikator titik, tombol `Lewati`, dan CTA akhir |
| Autentikasi & Pemulihan Akun (`2.1–2.4`) | • Pendaftaran akun baru dengan validasi nama, email, kata sandi, dan persetujuan syarat<br>• Verifikasi kode OTP 4 digit dengan hitung mundur kirim ulang<br>• Masuk ke akun dan alur lupa kata sandi dengan umpan balik pengiriman tautan reset |
| Atur Profil & Budget Awal (`3.1–3.2b`) | • Memilih profil pengguna (`Anak Kos` / `Keluarga`) dan tempat tinggal<br>• Mengatur budget makan per hari atau per bulan dengan preset 1 baris, pembagian otomatis `30% · 40% · 30%`, dan opsi Mode Hemat Akhir Bulan |
| Selera, Pantangan & Pengingat Makan (`3.3–3.4`) | • Memilih pantangan makanan, alergi, dan tingkat pedas<br>• Mengaktifkan pengingat sarapan, makan siang, makan malam, dan catat pengeluaran dengan pratinjau notifikasi |
| Izin Lokasi, Ringkasan & Tur Beranda (`3.5–3.9`) | • Pratinjau peta sekitar untuk izin lokasi atau isi alamat secara manual<br>• Ringkasan 5 baris pengaturan awal yang dapat diubah per bagian<br>• Pilihan memulai Tur Beranda 3 langkah atau langsung masuk ke Beranda |

### 2. 🍽️ User (Pengguna Harian)

| Fitur | Deskripsi |
| :--- | :--- |
| Beranda, Lokasi & Notifikasi (`4.1–4.3`) | • Header profil, pemilih lokasi tersimpan (`LocationPickerSheet`), dan notifikasi dengan filter `Semua` / `Belum dibaca`<br>• Kartu hero sisa budget harian, tombol cepat `Scan Bahan` & `Rencana`, banner promo, kategori, rekomendasi menu, warung terdekat, feed kreator, dan tantangan mingguan |
| Cari Menu, Filter, Info Gizi & Ulasan (`5.1–5.8`) | • Halaman cari dengan riwayat pencarian yang dapat dihapus, chip populer, dan kartu kategori 2×2<br>• Hasil pencarian, filter & urutkan (`FilterSortSheet`), serta tampilan hasil kosong dengan saran<br>• Detail menu mode `Beli Jadi` dan `Masak Sendiri`, halaman Info Gizi dengan grafik donat 3 segmen & 5 bar kebutuhan harian, daftar ulasan, dan form tulis ulasan |
| Peta Warung, Detail & Rute (`6.1–6.3b`) | • Peta warung interaktif di atas `img_peta_dasar` dengan pin harga dan filter chip<br>• Detail warung berisi status buka, jam operasional, dan daftar menu<br>• Rute menuju warung mode `Jalan kaki` dan `Motor` lengkap dengan polyline biru, langkah arah, dan tombol buka Google Maps |
| Catat Pengeluaran, Pantau Budget & Laporan (`7.1–7.10`) | • Sheet catat pengeluaran (`LogExpenseSheet`) dan konfirmasi pengeluaran tercatat<br>• Pantau budget tab `Hari ini`, `Minggu ini`, dan `Bulan ini` (hero hijau, 3 kartu statistik berilustrasi, split bar `Cara makan`, dan bar chart mingguan)<br>• Panduan cara kerja budget, ubah budget harian/bulanan, riwayat dengan filter `Semua` / `Beli jadi` / `Masak`, detail pengeluaran, dialog hapus, dan banner peringatan budget |
| Scan Bahan & Mode Masak Interaktif (`8.1–8.14`) | • Panduan scan dan dialog izin kamera<br>• Antarmuka kamera scan dengan 3 status (`Memindai`, `Terdeteksi`, `Gagal`) dan chip bahan berilustrasi<br>• Periksa bahan & tambah manual, resep yang cocok, detail resep, serta ringkasan cara masak<br>• Mode masak 4 langkah dengan foto langkah asli (`img_cooking_step_1..4`), progress bar 4 segmen, timer gelap `#1B2A21`, dan layar Selesai Masak dengan toggle catat budget & rating |
| Resep Komunitas, Komentar, Recook & Koleksi (`9.1–9.7`) | • Hub Resep dengan pencarian, banner scan, koleksi 2×2, kreator pilihan, dan FAB `Tulis Resep`<br>• Komentar dengan tab `Terbaru` / `Terpopuler`, balas komentar, lapor komentar, dan dialog laporan terkirim<br>• Kirim foto recook, profil kreator publik (`Ikuti` & kirim pesan), dan folder koleksi resep tersimpan |
| Rencana Makan Mingguan & Daftar Belanja (`10.1–10.8`) | • Tab `Minggu ini` dan `Minggu depan` (empty state `img_empty_rencana` dengan 3 opsi penyusunan)<br>• Strip 7 hari, slot sarapan/siang/malam, dan sheet pilih menu sesuai sisa budget<br>• Wizard buat rencana otomatis 3 tahap (`Form` → `Menyusun` → `Pratinjau`)<br>• Daftar belanja per kategori dengan checkbox bulat, progres beli, estimasi total, dan tombol bagikan |
| Profil, Favorit, Pencapaian & Pusat Bantuan (`11.1–11.7`) | • Ringkasan profil dengan 3 kartu statistik berilustrasi (Streak, Hemat, Lencana) dan dialog konfirmasi keluar<br>• Edit profil, preferensi makan, daftar favorit (`Menu`, `Resep`, `Warung`), dan pengaturan pengingat makan<br>• Halaman Pencapaian dengan hero Streak 9 hari hijau `#0A835D`, 7 indikator harian, tantangan mingguan, dan grid lencana 3×2<br>• Pusat Bantuan dengan pencarian FAQ, filter topik, accordion jawaban, dan kontak dukungan |

### 3. 👨‍🍳 Kreator Resep

| Fitur | Deskripsi |
| :--- | :--- |
| Aktivasi & Panduan Jadi Kreator (`12.1`) | • Halaman informasi manfaat menjadi kreator dengan ilustrasi `img_jadi_kreator`<br>• Kartu 3 keuntungan terpadu, checkbox persetujuan Panduan Komunitas, dan aktivasi role Kreator |
| Dasbor Kreator & Statistik (`12.2`) | • Ringkasan profil kreator, 4 metrik statistik (Dilihat, Disimpan, Recook, Pengikut), dan grafik kunjungan 7 hari<br>• Tab pengelolaan resep (`Terbit`, `Draf`, `Recook`), daftar aktivitas terbaru, dan FAB `Tulis Resep` |
| Wizard Tulis Resep — Info, Bahan & Langkah (`12.3–12.5s`) | • Form 4 tahap dengan indikator progres dan opsi simpan draf<br>• Input foto utama, judul, cerita singkat, kategori, durasi, dan tingkat kesulitan<br>• Pengaturan porsi, tambah bahan & kelompok bahan lewat bottom sheet, kalkulasi otomatis biaya per porsi, serta editor langkah memasak |
| Pratinjau, Visibilitas & Publikasi Resep (`12.6–12.7`) | • Pratinjau tampilan kartu resep di beranda pengguna<br>• Pilihan visibilitas (`Publik` / `Privat`), simpan draf, terbitkan resep, dan halaman konfirmasi `Resepmu sedang ditinjau` |
