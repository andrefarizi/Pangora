const LABELS: Record<string, string> = {
  // Peran
  USER: 'Pengguna',
  CREATOR: 'Kreator',
  MODERATOR: 'Moderator',
  DATA_ADMIN: 'Admin Data',
  SUPER_ADMIN: 'Super Admin',
  // Status akun
  ACTIVE: 'Aktif',
  WARNED: 'Diperingati',
  BLOCKED: 'Diblokir',
  // Status resep
  DRAFT: 'Draf',
  IN_REVIEW: 'Menunggu tinjauan',
  PUBLISHED: 'Terbit',
  REJECTED: 'Ditolak',
  // Laporan, usulan, dan tiket
  PENDING: 'Menunggu',
  RESOLVED: 'Selesai',
  DISMISSED: 'Diabaikan',
  APPROVED: 'Disetujui',
  OPEN: 'Terbuka',
  IN_PROGRESS: 'Diproses',
  COMMENT: 'Komentar',
  RECOOK: 'Recook',
  REVIEW: 'Ulasan',
  // Bahan
  SAYUR: 'Sayur',
  LAUK: 'Lauk',
  POKOK: 'Makanan pokok',
  BUMBU: 'Bumbu',
  BUAH: 'Buah',
  // Alat masak
  STOVE: 'Kompor',
  RICE_COOKER: 'Rice cooker',
  NO_COOK: 'Tanpa masak',
  // Log audit: aksi
  SEED_INIT: 'Menyiapkan data awal',
  APPROVE_RECIPE: 'Menerbitkan resep',
  REJECT_RECIPE: 'Menolak resep',
  REPORT_RESOLVED: 'Menindak laporan',
  REPORT_DISMISSED: 'Mengabaikan laporan',
  UPDATE_USER_STATUS: 'Mengubah status akun',
  UPDATE_USER_ROLE: 'Mengubah peran akun',
  CREATE_WARUNG: 'Menambah warung',
  UPDATE_WARUNG: 'Mengubah warung',
  SURVEY_WARUNG: 'Menandai warung disurvei',
  CREATE_MENU: 'Menambah menu',
  WARUNG_PROPOSAL_APPROVED: 'Menyetujui usulan warung',
  WARUNG_PROPOSAL_REJECTED: 'Menolak usulan warung',
  CREATE_INGREDIENT: 'Menambah bahan',
  UPDATE_INGREDIENT: 'Mengubah bahan',
  DELETE_INGREDIENT: 'Menghapus bahan',
  CREATE_BANNER: 'Menambah banner',
  UPDATE_BANNER: 'Mengubah banner',
  DELETE_BANNER: 'Menghapus banner',
  CREATE_CHALLENGE: 'Menambah tantangan',
  UPDATE_CHALLENGE: 'Mengubah tantangan',
  SEND_BROADCAST: 'Mengirim broadcast',
  TICKET_OPEN: 'Membuka lagi tiket',
  TICKET_IN_PROGRESS: 'Memproses tiket',
  TICKET_RESOLVED: 'Menyelesaikan tiket',
  UPDATE_SETTINGS: 'Mengubah pengaturan',
  // Log audit: objek
  SYSTEM: 'Sistem',
  RECIPE: 'Resep',
  REPORT: 'Laporan',
  WARUNG: 'Warung',
  WARUNG_PROPOSAL: 'Usulan warung',
  MENU: 'Menu',
  INGREDIENT: 'Bahan',
  BANNER: 'Banner',
  CHALLENGE: 'Tantangan',
  BROADCAST: 'Broadcast',
  TICKET: 'Tiket',
  SETTINGS: 'Pengaturan',
};

export function label(code?: string | null): string {
  if (!code) return '-';
  return LABELS[code] || code;
}

const DETAIL_LABELS: Record<string, string> = {
  title: 'Judul',
  name: 'Nama',
  warungName: 'Warung',
  subject: 'Tiket',
  reason: 'Alasan',
  accountStatus: 'Status',
  role: 'Peran',
  targetType: 'Jenis',
  note: 'Catatan',
  reply: 'Balasan',
  recipients: 'Penerima',
  priceIdr: 'Harga',
  avgPriceIdr: 'Harga',
  lowestPriceIdr: 'Harga termurah',
  hemat_threshold_idr: 'Ambang hemat',
  review_sla_hours: 'Batas tinjauan (jam)',
  stale_price_days: 'Usia harga (hari)',
};

/** Mengubah detail log audit menjadi kalimat pendek, bukan JSON mentah. */
export function describeDetails(details: Record<string, unknown> | null): string {
  if (!details) return '-';
  const parts = Object.entries(details)
    .filter(([key, value]) => key in DETAIL_LABELS && value !== null && value !== '')
    .map(([key, value]) => `${DETAIL_LABELS[key]}: ${typeof value === 'string' ? label(value) : value}`);
  return parts.join(' · ') || '-';
}
