# Membuat qa-report/laporan-bug.html dari daftar bug + folder bukti*/ (gambar bukti hanya ada di komputer penguji).
# Jalankan: python qa-report/buat_laporan.py  (butuh Pillow)
import base64, html, io, os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
K, T, S, R = "Kritis", "Tinggi", "Sedang", "Rendah"

# (tingkat, area, judul, langkah, seharusnya, yang terjadi, bukti, lokasi kode)
BUGS = [
 (K, "Masuk & daftar", "Bisa masuk tanpa kata sandi yang benar",
  "1) Matikan server, isi kata sandi asal, tekan Masuk. 2) Server hidup, isi email \"bukanemail\", tekan Masuk.",
  "Ditolak dengan pesan kesalahan.",
  "Tetap masuk ke Beranda dan melihat data Raka. Semua error selain 401/403 dianggap \"offline\" lalu diloloskan. (Email benar + sandi salah saat server hidup sudah ditolak dengan benar.)",
  ["login_password_salah", "profil_tanpa_login"], "PangoraAppState.kt:281 performLogin"),
 (K, "Akun", "Data akun sebelumnya terlihat oleh akun berikutnya",
  "Masuk sebagai Raka → Keluar → masuk sebagai Siti → buka Rencana.",
  "Siti belum punya rencana, jadi layarnya kosong.",
  "Rencana makan milik Raka tampil lengkap. Keluar akun tidak membersihkan data di memori.",
  ["rencana_siti_data_raka"], "PangoraAppState.kt – logout & hydrateFromBackend (126)"),
 (K, "Akun", "Akun baru berisi data orang lain",
  "Daftar akun baru, selesaikan setup, buka Beranda dan Profil.",
  "Pengeluaran Rp0, streak 0, tanpa resep.",
  "Terpakai Rp23.000, 2 dari 3 makan, streak 9 hari, 3 lencana, \"Dasbor Kreator · 4 resep\", lokasi \"Kos Raka\". Data contoh dipakai sebagai isi awal dan tidak diganti setelah verifikasi OTP.",
  ["beranda_akun_baru", "profil_akun_baru"], "PangoraAppState.kt – nilai awal dari PangoraMockData; hydrate tidak dipanggil setelah OTP"),
 (K, "Budget", "Catatan yang dibuat saat offline hilang permanen",
  "Putuskan server → catat pengeluaran → sambungkan lagi → buka ulang aplikasi.",
  "Catatan dikirim saat online, atau pengguna diberi tahu bahwa gagal.",
  "Muncul \"Makan siang beres!\", tetapi catatan hilang setelah dibuka ulang dan tidak pernah ada di database.",
  ["offline_catat_sukses", "offline_catatan_hilang"], "PangoraAppState.kt:544 addExpense – ApiResult.Error -> Unit"),
 (K, "Pencarian", "Pencarian yang diketik tidak bisa dijalankan",
  "Beranda → kolom cari → ketik \"soto\" → tekan tombol centang di keyboard.",
  "Daftar hasil \"soto\" terbuka.",
  "Tidak terjadi apa-apa. Keyboard menampilkan Selesai, bukan Cari. Hanya chip siap pakai yang berfungsi.",
  ["cari_soto_keyboard"], "PangoraInputs.kt – belum ada ImeAction.Search"),
 (K, "Kreator", "Resep yang diterbitkan bukan resep yang ditulis",
  "Tulis Resep → ganti judul jadi \"Tahu Goreng QA\" → lanjut → Terbitkan.",
  "Bahan, langkah, dan cerita sesuai isian.",
  "Server selalu menerima bayam, tempe, telur, 2 langkah tetap, dan cerita \"Resep hemat dari Studio Kreator Pangora\". Isian pengguna dibuang; fotonya pun foto Tumis Bayam.",
  ["tulis_resep_langkah", "tulis_resep_pratinjau"], "PangoraAppState.kt:850 publishCreatorRecipe"),
 (K, "Scan", "Hasil scan palsu",
  "Buka Scan Bahan tanpa memotret apa pun.",
  "Belum ada bahan sampai foto diproses.",
  "Langsung tertulis \"3 bahan terdeteksi: Telur, Tempe, Bayam\". Kalau server gagal mengenali gambar, bahan yang sama juga dikirim dengan keyakinan 98%.",
  ["scan_3_bahan_tanpa_foto"], "ScanCameraScreen.kt:392; fallback deteksi di backend"),

 (T, "Masuk & daftar", "Lupa kata sandi tidak mengirim apa pun",
  "Masuk → Lupa kata sandi → Kirim Link Reset.", "Server mengirim email reset.",
  "Tidak ada permintaan ke server, tetapi muncul pesan bahwa tautan sudah dikirim.",
  ["lupa_sandi"], "PangoraNavGraph.kt:244 – endpoint /forgot-password di server sudah ada, tetapi tidak dipanggil"),
 (T, "Masuk & daftar", "Pendaftaran gagal tetap lanjut ke OTP",
  "Daftar dengan email \"salahformat\".", "Pesan bahwa format email salah.",
  "Server menolak (400), tetapi layar OTP terbuka dan menulis \"Kami kirim kode 4 digit ke salahformat\".",
  ["otp_email_format_salah"], "PangoraAppState.kt:312 performRegister"),
 (T, "Setup awal", "Budget Rp0 diterima, lalu seluruh data setup hilang",
  "Setup → isi budget 0 → selesaikan.", "Ada batas minimum yang jelas (server mewajibkan Rp5.000).",
  "Aplikasi menerima, server menolak (400) tanpa pemberitahuan, dan semua pilihan setup tidak tersimpan.",
  ["setup2_budget_0"], "SetupBudgetScreen.kt; PUT /me/onboarding"),
 (T, "Setup awal", "Izin lokasi dan notifikasi tidak pernah diminta",
  "Setup → Aktifkan Pengingat → Izinkan Lokasi.", "Dialog izin Android muncul.",
  "Tidak ada dialog. Lokasi diisi \"Kos Raka, Jl. Melati\". Karena izin notifikasi tidak ada, pengingat makan tidak akan muncul di Android 13+.",
  ["setup6_setelah_izinkan_lokasi"], "LocationPermissionScreen.kt:201; SetupReminderScreen.kt"),
 (T, "Budget", "Lewat budget tetap ditulis \"Sesuai budget\"",
  "Budget Rp25.000, catat sampai Rp35.000.", "Peringatan lewat Rp10.000.",
  "Tertulis \"Sesuai budget\", 100%, sisa Rp0. Persentase dibatasi 100 sebelum diperiksa.",
  ["budget_setelah_catat"], "BudgetMonitorScreen.kt:183"),
 (T, "Budget", "Tab Minggu dan Bulan berisi angka tetap",
  "Pantau Budget → Bulan ini (diuji bulan Desember).", "Total Desember dari catatan pengguna.",
  "Selalu \"November Rp560.000 dari Rp750.000\"; mingguan selalu Rp138.000. \"Hemat bulan ini Rp64rb\" juga tetap, dari server.",
  ["budget_bulanan"], "BudgetMonitorScreen.kt:94, 278; backend/src/routes/profile.ts:51"),
 (T, "Budget", "Edit pengeluaran membuat catatan ganda",
  "Buka detail pengeluaran → Edit → ubah nominal → Simpan.", "Catatan lama berubah.",
  "Catatan lama tetap ada dan catatan baru ditambahkan, jadi total membengkak.",
  ["edit_jadi_duplikat"], "PangoraNavGraph.kt:616 (memakai addExpense/POST, bukan PATCH)"),
 (T, "Menu", "\"Mulai Masak\" membuka resep yang salah",
  "Menu Gado-gado → Mulai Masak.", "Cara masak gado-gado.",
  "Terbuka Tumis Bayam Tempe + Telur Dadar.",
  ["masak_gadogado_salah_resep"], "PangoraNavGraph.kt – detail menu → mode masak"),
 (T, "Menu", "Ulasan bintang 1 berubah jadi pujian",
  "Tulis ulasan bintang 1 tanpa teks → Kirim.", "Tersimpan tanpa teks.",
  "Tampil sebagai \"Enak dan pas di budget!\". Pada percobaan ini juga tidak ada permintaan yang sampai ke server walau tertulis berhasil. Ulasan di halaman gado-gado membahas ayam bakar.",
  ["ulasan_bintang1_terkirim"], "WriteReviewScreen.kt:143"),
 (T, "Pencarian", "Filter harga tidak berpengaruh",
  "Filter → Termurah + ≤Rp10rb → Terapkan.", "Hanya menu ≤Rp10.000, dari yang termurah.",
  "13 menu tetap muncul dan yang pertama Rp15.000. \"Di bawah Rp10rb · 48 menu\" juga hanya menampilkan 8 menu, termasuk yang Rp12.000.",
  ["filter_hasil", "cari_dibawah_10rb"], "FilterSortSheet.kt:108; SearchScreen.kt:189"),
 (T, "Warung", "\"Buka sekarang\" menampilkan warung tutup",
  "Peta → Buka sekarang pada pukul 23.16.", "Hanya warung yang masih buka.",
  "5 warung muncul, termasuk Warung Bu Sri yang tutup pukul 21.00.",
  ["peta_buka_sekarang_2316"], "WarungMapScreen.kt:84 – isOpen tidak dihitung dari jam"),
 (T, "Scan", "Kecocokan resep mengabaikan bahan",
  "Isi hanya \"Wortel\" → Cari Resep.", "Resep berbahan wortel di urutan teratas.",
  "Tumis Bayam Tempe \"3/3 bahan cocok\", sedangkan sayur sop yang memakai wortel hanya 1/3.",
  ["resep_cocok_hanya_wortel"], "MatchedRecipesScreen.kt:71 – angka bawaan data"),
 (T, "Rencana", "Pratinjau rencana otomatis tidak nyata",
  "Rencana Otomatis → 3 hari → Susun → Terapkan.", "Pratinjau sama dengan rencana yang diterapkan.",
  "Pratinjau selalu Rp142.000, 16–18 November, untuk 3 maupun 7 hari. Setelah diterapkan, isinya menu lain untuk 23–29 Desember (7 hari, bukan 3).",
  ["rencana_otomatis_hasil_3_hari", "rencana_otomatis_diterapkan"], "AutoMealPlanWizardScreen.kt:180; pilihan hari tidak dikirim lewat onApplyPlan"),
 (T, "Komunitas", "Komentar sama di semua resep",
  "Kirim komentar di Tumis Bayam → buka komentar Sayur Sop.", "Komentar terpisah per resep.",
  "Komentar yang sama muncul di resep lain, termasuk komentar contoh dari akun_promo99. Komentar dari server tidak pernah dimuat.",
  ["komentar_sama_di_resep_lain"], "PangoraNavGraph.kt:753"),
 (T, "Komunitas", "Profil kreator tertukar dan ikuti tidak tersimpan",
  "Resep → kreator Bu Yanti → Ikuti.", "Profil Bu Yanti, status ikuti tersimpan.",
  "Terbuka Dapur Mbak Rina. Server menolak ikuti (400, id \"c1\"), tetapi tombol berubah jadi \"Diikuti\".",
  ["kreator_bu_yanti_salah"], "PangoraNavGraph.kt:397, 781; PangoraAppState.kt:522"),
 (T, "Profil", "Profil tidak valid tetap \"berhasil disimpan\"",
  "Edit Profil → kosongkan nama, email \"abc\" → Simpan.", "Pesan kesalahan per kolom.",
  "Server menolak (400), aplikasi menulis \"Profil berhasil disimpan\" dan namanya jadi kosong.",
  ["edit_profil_tidak_valid"], "PangoraAppState.kt:414 saveProfileUpdate"),
 (T, "Profil", "Pengaturan pengingat kembali ke awal",
  "Pengingat Makan → matikan Sarapan, nyalakan Catat harian → buka ulang aplikasi.", "Pilihan tetap tersimpan.",
  "Sarapan menyala lagi dan Catat harian mati lagi. Tidak ada permintaan ke server.",
  ["pengingat_setelah_buka_ulang"], "PangoraAppState.kt:718 toggleReminder"),

 (S, "Rencana", "Tanggal rencana salah",
  "Buka Rencana.", "Judul minggu sesuai tanggal hari ini.",
  "Judul \"9–15 November\", tetapi harinya 16–22, padahal sekarang Desember. \"Minggu depan\" memakai tanggal yang sama.",
  ["rencana_makan", "rencana_minggu_depan"], "MealPlanScreen.kt:125"),
 (S, "Rencana", "\"Pas di budget\" padahal lewat",
  "Rencana hari Sabtu, Rp28.000 dari Rp25.000.", "Peringatan lewat Rp3.000.",
  "Tertulis \"Pas di budget\". Yang diperiksa hanya apakah semua slot terisi.",
  ["rencana_makan"], "MealPlanScreen.kt:258"),
 (S, "Kreator", "Form Tulis Resep sudah terisi resep lain",
  "Dasbor Kreator → Tulis Resep.", "Form kosong.",
  "Judul, cerita, foto, bahan, dan langkah Tumis Bayam sudah terisi.",
  ["tulis_resep_terisi_otomatis"], "WriteRecipeScreens.kt:84, 334"),
 (S, "Masuk & daftar", "Form masuk, daftar, OTP, dan lupa sandi sudah terisi",
  "Buka tiap layar.", "Kolom kosong.",
  "Berisi data Raka, dan OTP terisi \"4829\" sehingga harus dihapus dulu.",
  ["daftar_terisi_otomatis", "otp_fokus"], "LoginScreen.kt:50; RegisterScreen.kt:50; VerifyOtpScreen.kt:46; ForgotPasswordScreen.kt:40"),
 (S, "Setup awal", "\"Udang\" dan \"Tidak ada\" bisa dipilih bersamaan",
  "Setup alergi → pilih Udang, lalu Tidak ada.", "Salah satunya otomatis lepas.",
  "Keduanya terpilih.", ["setup3_udang_dan_tidak_ada"], "TasteRestrictionsScreen.kt:56"),
 (S, "Komunitas", "Recook terkirim tanpa foto",
  "Kirim Recook tanpa memilih foto.", "Foto wajib, atau dijelaskan bahwa opsional.",
  "Diterima dan ditulis berhasil.", ["recook_terkirim_tanpa_foto"], "Form recook"),
 (S, "Komunitas", "Pencarian \"tempe orek\" kosong",
  "Resep → chip \"tempe orek\".", "Orek Tempe Telur muncul.",
  "Bagian kreator yang diikuti jadi kosong tanpa pesan.",
  ["resep_tempe_orek_kosong"], "RecipesHubScreen.kt"),
 (S, "Komunitas", "Jumlah koleksi tidak sesuai",
  "Akun tanpa resep tersimpan → Koleksi Resep.", "0 resep tersimpan.",
  "Tertulis \"Semua Tersimpan · 12 resep\" dan Tumis Bayam Tempe muncul sebagai resep tersimpan.",
  ["koleksi_akun_baru"], "Layar koleksi resep"),
 (S, "Profil", "Angka pencapaian saling bertentangan",
  "Akun baru: bandingkan Profil dan Pencapaian.", "Angkanya sama.",
  "Profil: streak 0 dan 0 lencana. Pencapaian: streak 9 hari dan 3 dari 6 lencana.",
  ["pencapaian_akun_baru"], "Layar pencapaian memakai data contoh"),
 (S, "Budget", "Gizi selalu 420 kkal",
  "Catat makanan apa pun.", "Gizi sesuai menu, atau ditandai perkiraan.",
  "Setiap catatan dihitung 420 kkal.", ["offline_catatan_hilang"], "PangoraAppState.kt:555"),
 (S, "Navigasi", "Tombol kembali membuka layar yang sudah selesai",
  "Selesaikan setup → Beranda → tekan Kembali.", "Aplikasi keluar.",
  "Kembali ke \"Semua siap\". Setelah menghapus catatan, Kembali juga membuka layar sukses catatan yang sudah dihapus. Di layar Masuk setelah keluar akun, panah kembali tidak bereaksi.",
  ["kembali_dari_beranda_ke_setup"], "PangoraNavGraph.kt – popUpTo"),

 (R, "Budget", "Tanggal mentah di detail pengeluaran",
  "Buka detail pengeluaran.", "\"Selasa, 22 Desember 2026\".",
  "\"Tue Dec 22 2026 00:00:00 GMT+0700 (Western Indonesia Time)\".",
  ["detail_pengeluaran"], "Format tanggal di PangoraMappers.kt / backend"),
 (R, "Pencarian", "Tombol \"Terapkan Filter\" terpotong",
  "Buka Filter & Urutkan.", "Tombol terlihat penuh.",
  "Tombol terpotong di tepi bawah. Tombol simpan di form Catat juga tersembunyi sampai digulir.",
  ["filter_sheet"], "FilterSortSheet.kt:108; LogExpenseSheet"),
 (R, "Scan", "\"Masak Lagi\" kembali ke Beranda",
  "Selesaikan mode masak → Masak Lagi.", "Mode masak resep yang sama dimulai lagi.",
  "Pindah ke Beranda.", ["masak_lagi_ke_beranda"], "CookingScreens.kt:677"),
]

# Hasil perbaikan per bug, urut sama dengan BUGS: (yang diperbaiki, bukti sesudah)
FIX = [
 ("Hanya jawaban server yang bisa meloloskan. Server mati, sandi salah, dan format email salah masing-masing punya pesan sendiri.", ["01_server_mati", "01_email_salah_format"]),
 ("Semua data di memori dan di penyimpanan HP dibersihkan saat keluar.", ["02_rencana_siti", "02_favorit_siti"]),
 ("Data contoh tidak lagi dipakai sebagai isi awal. Akun baru mulai dari nol.", ["03_beranda_akun_baru", "24_profil_akun_baru"]),
 ("Catatan masuk antrean di HP dan terkirim sendiri begitu server terhubung, tanpa dobel.", ["04_tersimpan_offline", "04_setelah_online"]),
 ("Kata yang diketik bisa dicari lewat keyboard maupun tombol.", ["05_ketik_soto", "05_hasil_soto"]),
 ("Judul, bahan, takaran, langkah, dan harga terkirim persis seperti yang ditulis.", ["06_langkah2_isi", "06_terkirim"]),
 ("Daftar mulai kosong dan hasil palsu di server dihapus. Bahan juga bisa ditulis manual.", ["07_belum_ada_bahan", "07_tanpa_izin"]),
 ("Ada alur kode, sandi baru, lalu masuk lagi.", ["08_kode_terkirim", "08_sandi_baru"]),
 ("Isian diperiksa dulu. OTP hanya terbuka bila server menerima pendaftaran.", ["09_daftar_salah_format"]),
 ("Budget di bawah batas ditolak di aplikasi dan di server.", ["10_budget_nol"]),
 ("Dialog izin Android muncul saat tombolnya ditekan.", ["11_izin_lokasi", "11_izin_notifikasi"]),
 ("Status dan warnanya mengikuti sisa budget.", ["12_melebihi_budget"]),
 ("Angka Minggu dan Bulan dihitung dari catatan asli.", ["13_minggu", "13_bulan"]),
 ("Edit mengubah catatan yang sama.", ["14_setelah_edit"]),
 ("Setiap menu membuka resepnya sendiri.", ["15_detail_menu", "15_resep_benar"]),
 ("Bintang dan komentar tersimpan apa adanya.", ["16_ulasan_bintang1"]),
 ("Filter harga dikirim ke server dan hasilnya sesuai.", ["17_hasil_10rb"]),
 ("Status buka dihitung dari jam operasional.", ["18_buka_sekarang"]),
 ("Skor kecocokan dihitung dari bahan yang dipilih.", ["19_bahan", "19_resep_cocok"]),
 ("Rencana yang diterapkan sama persis dengan pratinjaunya.", ["20_pratinjau", "20_kamis"]),
 ("Komentar dimuat per resep.", ["21_komentar_orek", "21_komentar_lain"]),
 ("Profil sesuai kreatornya dan status ikuti tersimpan.", ["22_profil_rina"]),
 ("Nama, email, dan nomor HP diperiksa sebelum disimpan.", ["23_tidak_valid"]),
 ("Pilihan pengingat tersimpan setelah aplikasi dibuka ulang.", ["24_setelah_buka_ulang"]),
 ("Tanggal mengikuti kalender asli.", ["25_rencana", "25_minggu_depan"]),
 ("Rencana yang melewati budget ditandai merah.", ["26_melebihi"]),
 ("Formulir mulai kosong.", ["27_formulir_kosong"]),
 ("Semua formulir akun mulai kosong.", ["28_login_kosong", "28_otp_kosong"]),
 ("\"Tidak ada\" dan alergi saling membatalkan.", ["29_tidak_ada_saja", "29_kacang_menghapus_tidak_ada"]),
 ("Foto wajib dan benar-benar terunggah.", ["30_recook_tanpa_foto", "30_recook_dengan_foto"]),
 ("Pencarian mencocokkan setiap kata.", ["31_tempe_orek"]),
 ("Jumlah koleksi dihitung dari resep di dalamnya.", ["32_resep", "32_15_menit"]),
 ("Streak, lencana, dan tantangan memakai sumber data yang sama.", ["33_pencapaian", "33_profil"]),
 ("Gizi diambil dari menu yang dicatat.", ["12_melebihi_budget"]),
 ("Layar yang sudah selesai dikeluarkan dari riwayat kembali.", []),
 ("Tanggal ditulis dalam bahasa Indonesia.", ["36_detail_tanggal"]),
 ("Lembar filter dan isian tidak lagi terpotong atau tertutup keyboard.", ["37_filter", "37_lembar_catat"]),
 ("\"Masak Lagi\" kembali ke mode masak resep yang sama.", ["38_selesai", "38_masak_lagi"]),
]
assert len(FIX) == len(BUGS)

# Bug tambahan aplikasi yang ketemu saat menguji ulang: (judul, perbaikan, bukti)
TAMBAHAN = [
 ("Akun baru melewati pengaturan awal", "Setelah OTP benar, akun baru sempat langsung masuk Beranda. Sekarang masuk ke langkah 1.", ["28_akun_baru_ke_setup"]),
 ("Nama kosong di \"Semua siap, !\"", "Terjadi bila aplikasi dibuka ulang di tengah pengaturan awal. Sekarang namanya tampil.", ["28_ringkasan_setup"]),
 ("Banner dari panel admin tidak pernah tampil", "Sekarang tampil di Beranda dan tombolnya tidak terjepit teks panjang.", ["w_banner_di_aplikasi"]),
 ("Izin kamera ditolak menjadi jalan buntu", "Ada pilihan \"Tulis bahan tanpa kamera\".", ["07_ditolak"]),
 ("Kreator tidak tahu resepnya di-recook", "Kreator menerima notifikasi, dan hitungan recook sudah benar.", ["06_dasbor"]),
]

# Audit panel admin: (tingkat, judul, yang terjadi, perbaikan, bukti sebelum, bukti sesudah)
WEB = [
 (K, "Email dan kata sandi admin sudah terisi di halaman masuk", "Siapa pun yang membuka alamat panel bisa langsung masuk.", "Formulir kosong dan daftar akun contoh dihapus dari halaman.", ["w_login"], ["w_login", "w_login_salah"]),
 (K, "Masuk lewat Google cukup dengan menulis email", "Server memberi sesi untuk email mana pun tanpa memeriksa token Google.", "Jalur ini ditutup sampai pemeriksaan token dibuat.", [], []),
 (K, "Batas peran admin tidak dijaga", "Moderator bisa mengubah status Super Admin dan pengaturan. Admin Data bisa memblokir pengguna.", "Server membatasi modul per peran, dan menu panel mengikuti. Akun admin serta akun sendiri tidak bisa diblokir sembarangan.", [], ["w_peran_moderator", "w_peran_data", "w_terlarang"]),
 (T, "Akun yang diblokir tetap bisa dipakai", "Token lama tetap berlaku setelah akun diblokir.", "Akses putus saat itu juga, dan pulih bila diaktifkan lagi.", ["w_pengguna"], ["w_pengguna", "w_pengguna_blokir", "w_pengguna_peran"]),
 (T, "Laporan ulasan dan recook tidak menyembunyikan apa pun", "Hanya komentar yang benar-benar hilang.", "Ketiganya hilang dari aplikasi, dan rata-rata rating dihitung ulang.", ["w_laporan"], ["w_laporan", "w_laporan_konfirmasi"]),
 (T, "Grafik dan jumlah pengguna tidak benar", "Grafik mingguan berisi angka tetap, dan admin ikut dihitung sebagai pengguna.", "Semua angka diambil dari database.", ["w_ringkasan"], ["w_ringkasan"]),
 (T, "Balasan tiket selalu kalimat yang sama", "Admin tidak bisa menulis jawaban, dan pengguna tidak menerimanya.", "Jawaban ditulis sendiri dan masuk ke notifikasi pengguna.", ["w_tiket"], ["w_tiket", "w_tiket_balas"]),
 (T, "Pengaturan tidak berpengaruh dan menerima angka negatif", "Nilai -5 tersimpan, dan tidak ada yang memakai pengaturannya.", "Nilai diperiksa, dikonfirmasi, dan dipakai oleh label Hemat serta penanda harga lama.", ["w_pengaturan"], ["w_pengaturan", "w_pengaturan_konfirmasi", "w_log"]),
 (T, "Resep yang sudah terbit bisa diputuskan lagi", "Menolak resep juga bisa tanpa alasan.", "Keputusan hanya untuk resep yang menunggu, resep terbit bisa ditarik, dan alasan wajib.", ["w_resep"], ["w_resep", "w_resep_terbit"]),
 (S, "Beberapa tantangan bisa aktif bersamaan", "Aplikasi hanya menampilkan satu.", "Mengaktifkan satu tantangan mematikan yang lain. Tujuan banner dipilih dari daftar.", ["w_kampanye"], ["w_kampanye", "w_banner_baru"]),
 (S, "Bahan mudah terhapus dan bisa kembar", "Hapus tanpa konfirmasi, dan menghapus bahan yang tidak ada tetap dianggap berhasil.", "Ada konfirmasi, pencarian, ubah data, dan penolakan nama kembar.", ["w_bahan"], ["w_bahan", "w_bahan_kembar", "w_bahan_hapus"]),
 (S, "Data warung tidak bisa diperbaiki, usulan bisa disetujui dua kali", "Menyetujui ulang membuat warung ganda.", "Harga dan data bisa diubah saat survei, dan usulan hanya bisa diputuskan sekali.", ["w_warung"], ["w_warung", "w_warung_ubah", "w_usulan_konfirmasi"]),
 (S, "Sesi habis dan server mati tidak dijelaskan", "Halaman kosong atau pesan teknis.", "Sesi diperpanjang sendiri. Bila gagal, ada penjelasan dan tombol Coba lagi.", [], ["w_sesi_habis", "w_hp_server_mati"]),
 (S, "Server mati bila database terputus", "Satu gangguan database menghentikan seluruh server.", "Server tetap hidup dan tersambung lagi sendiri.", [], []),
 (R, "Panel tidak bisa dipakai di layar HP", "Menu samping selalu terbuka dan menghabiskan lebar layar.", "Menu menjadi laci dan halaman tidak bergeser ke samping.", [], ["w_hp_ringkasan", "w_hp_menu"]),
]
UJI = [
 "49 dari 49 tes server lolos, termasuk aturan hak akses admin.",
 "49 pemeriksaan klik di panel admin lolos: alur utama 20, peran dan sesi 8, layar kecil dan server mati 6, masuk dan keluar 7, kelola pengguna 8.",
 "Tes unit Android lolos, aplikasi berhasil di-build, dan panel admin berhasil di-build untuk produksi.",
]
BELUM = [
 "HP asli, Android versi lama, dan navigasi 3 tombol.",
 "Scan lewat kamera sampai berhasil. Kamera sengaja tidak dibuka lagi; yang diuji adalah penulisan bahan manual dan penolakan izin.",
 "Munculnya notifikasi pengingat tepat pada jamnya.",
 "Peta memakai kunci Google Maps (kunci belum dipasang).",
]
SISA = [
 "Belum ada layanan email. Kode OTP dan reset sandi hanya muncul di server dan pesan mode pengembangan.",
 "Kata sandi akun contoh admin ada di README dan data awal. Ganti sebelum rilis.",
 "Masuk lewat Google ditutup sampai pemeriksaan token dibuat.",
 "Pecel Sayur, Nasi Merah Dada Ayam, Ayam Kecap Rice Cooker, dan 8 warung belum punya foto sendiri.",
]

def img(name, folder="bukti", w=420):
    im = Image.open(os.path.join(HERE, folder, name + ".png")).convert("RGB")
    im.thumbnail((w, w * 2.3))
    b = io.BytesIO(); im.save(b, "JPEG", quality=78)
    return "data:image/jpeg;base64," + base64.b64encode(b.getvalue()).decode()

e = html.escape
def pics(label, names, folder, title, w=420, cls=""):
    if not names: return ""
    ims = "".join(f'<img tabindex="0" alt="{label}: {e(title)}" src="{img(n, folder, w)}">' for n in names)
    return f'<figure class="{cls}"><figcaption>{label}</figcaption><div>{ims}</div></figure>'

cnt = {k: sum(b[0] == k for b in BUGS) for k in (K, T, S, R)}
cards = []
for i, ((sev, area, title, step, exp, act, imgs, loc), (fix, after)) in enumerate(zip(BUGS, FIX), 1):
    cards.append(f"""<article class="{sev.lower()}" id="b{i}"><p class="meta"><b>{sev}</b> · {e(area)} · BUG-{i:02d}</p>
<h3>{e(title)}</h3><dl><dt>Langkah</dt><dd>{e(step)}</dd><dt>Sebelumnya</dt><dd>{e(act)}</dd><dt>Sekarang</dt><dd class="ok">{e(fix)}</dd></dl>
<div class="pics">{pics("Sebelum", imgs, "bukti", title)}{pics("Sesudah", after, "bukti-sesudah", title)}</div></article>""")
extra = "".join(f"""<article><h3>{e(t)}</h3><p>{e(f)}</p><div class="pics">{pics("Sesudah", a, "bukti-sesudah", t)}</div></article>""" for t, f, a in TAMBAHAN)
web = "".join(f"""<article class="{s.lower()}" id="w{i}"><p class="meta"><b>{s}</b> · WEB-{i:02d}</p><h3>{e(t)}</h3>
<dl><dt>Sebelumnya</dt><dd>{e(a)}</dd><dt>Sekarang</dt><dd class="ok">{e(f)}</dd></dl>
<div class="pics">{pics("Sebelum", b, "bukti-web", t, 760, "wide")}{pics("Sesudah", c, "bukti-web-sesudah", t, 760, "wide")}</div></article>""" for i, (s, t, a, f, b, c) in enumerate(WEB, 1))
rows = "".join(f'<tr><td>BUG-{i:02d}</td><td>{b[0]}</td><td>{e(b[1])}</td><td><a href="#b{i}">{e(b[2])}</a></td></tr>' for i, b in enumerate(BUGS, 1))
rows += "".join(f'<tr><td>WEB-{i:02d}</td><td>{b[0]}</td><td>Panel admin</td><td><a href="#w{i}">{e(b[1])}</a></td></tr>' for i, b in enumerate(WEB, 1))
li = lambda xs: "".join(f"<li>{e(x)}</li>" for x in xs)
doc = f"""<!DOCTYPE html><html lang="id"><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>Laporan QA Pangora</title><style>
body{{font:16px/1.55 system-ui,sans-serif;background:#fbf8f1;color:#1b2a22;margin:0 auto;max-width:1040px;padding:32px 20px}}
h1{{margin:0}}h2{{margin-top:44px}}h3{{margin:4px 0 10px;font-size:19px}}a{{color:#0b6b4a}}
.tbl{{overflow-x:auto}}table{{border-collapse:collapse;width:100%;background:#fff}}td,th{{text-align:left;padding:7px 10px;border-bottom:1px solid #e8e3d8;vertical-align:top}}td:first-child{{white-space:nowrap}}
article{{background:#fff;border:1px solid #e8e3d8;border-radius:12px;padding:18px;margin:16px 0}}
.pics{{display:flex;gap:28px;flex-wrap:wrap}}figure{{margin:0;min-width:0}}figure>div{{display:flex;gap:10px;flex-wrap:wrap}}figcaption{{font-weight:600;font-size:14px;margin-bottom:6px;color:#5d6b63}}
.pics img{{width:170px;height:auto;border:1px solid #ddd6c8;border-radius:10px;display:block;cursor:zoom-in}}.wide img{{width:300px;max-width:100%}}
.pics img.big{{position:fixed;inset:0;margin:auto;width:auto;max-width:96vw;max-height:96vh;z-index:9;cursor:zoom-out;box-shadow:0 0 0 100vmax rgba(0,0,0,.7)}}
.meta{{margin:0;color:#5d6b63;font-size:14px}}.kritis .meta b{{color:#b3201c}}.tinggi .meta b{{color:#b4540a}}.sedang .meta b{{color:#7a6200}}
dt{{font-weight:600;font-size:14px;color:#5d6b63}}dd{{margin:0 0 9px}}.ok{{color:#0b6b4a}}
</style><h1>Laporan QA Pangora</h1>
<p>Ditemukan 22 Desember 2026, diperbaiki dan diuji ulang 23 Desember 2026. Emulator Pixel 8, Edge, server dan database lokal.</p>
<p><b>{len(BUGS)} bug aplikasi</b> ({cnt[K]} kritis, {cnt[T]} tinggi, {cnt[S]} sedang, {cnt[R]} rendah) <b>dan {len(WEB)} bug panel admin sudah diperbaiki.</b> Saat menguji ulang ketemu {len(TAMBAHAN)} bug tambahan, dan itu juga sudah diperbaiki.</p>
<h2>Hasil uji ulang</h2><ul>{li(UJI)}</ul>
<h2>Belum diuji</h2><ul>{li(BELUM)}</ul>
<h2>Perlu dibereskan sebelum rilis</h2><ul>{li(SISA)}</ul>
<h2>Daftar bug</h2><div class="tbl"><table><tr><th>No</th><th>Tingkat</th><th>Area</th><th>Bug</th></tr>{rows}</table></div>
<h2>Aplikasi Android</h2><p>Ketuk gambar untuk memperbesar.</p>{"".join(cards)}
<h2>Bug tambahan saat uji ulang</h2>{extra}
<h2>Panel admin</h2>{web}
<script>document.addEventListener('click',ev=>{{const b=document.querySelector('.big');if(b)b.classList.remove('big');else if(ev.target.matches('.pics img'))ev.target.classList.add('big')}});
document.addEventListener('keydown',ev=>{{const b=document.querySelector('.big');if(ev.key==='Escape'&&b)b.classList.remove('big');if(ev.key==='Enter'&&document.activeElement.matches('.pics img'))document.activeElement.click()}})</script></html>"""
out = os.path.join(HERE, "laporan-bug.html")
open(out, "w", encoding="utf-8").write(doc)
print(len(BUGS), len(WEB), len(TAMBAHAN), cnt, round(os.path.getsize(out) / 1e6, 1), "MB")
