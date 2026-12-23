const DAY_SHORT = ['Min', 'Sen', 'Sel', 'Rab', 'Kam', 'Jum', 'Sab'];
const DAY_FULL = ['Minggu', 'Senin', 'Selasa', 'Rabu', 'Kamis', 'Jumat', 'Sabtu'];
const MONTH_FULL = [
  'Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni',
  'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember',
];
const MONTH_SHORT = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];

export function startOfDay(d: Date): Date {
  return new Date(d.getFullYear(), d.getMonth(), d.getDate());
}

export function addDays(d: Date, days: number): Date {
  return new Date(d.getFullYear(), d.getMonth(), d.getDate() + days);
}

/** Tanggal lokal (bukan UTC) dalam format YYYY-MM-DD. */
export function toIsoDate(value: Date | string): string {
  const d = new Date(value);
  const mm = String(d.getMonth() + 1).padStart(2, '0');
  const dd = String(d.getDate()).padStart(2, '0');
  return `${d.getFullYear()}-${mm}-${dd}`;
}

/** Mengubah YYYY-MM-DD menjadi Date lokal, atau null kalau tanggalnya tidak nyata. */
export function parseIsoDate(iso: string): Date | null {
  const m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(iso);
  if (!m) return null;
  const d = new Date(Number(m[1]), Number(m[2]) - 1, Number(m[3]));
  return toIsoDate(d) === iso ? d : null;
}

function daysAgo(value: Date | string, now: Date = new Date()): number {
  return Math.round((startOfDay(now).getTime() - startOfDay(new Date(value)).getTime()) / 86_400_000);
}

/** "Hari ini", "Kemarin", atau "21 Des 2026". */
export function dayLabel(value: Date | string): string {
  const diff = daysAgo(value);
  if (diff === 0) return 'Hari ini';
  if (diff === 1) return 'Kemarin';
  const d = new Date(value);
  return `${d.getDate()} ${MONTH_SHORT[d.getMonth()]} ${d.getFullYear()}`;
}

/** Kelompok notifikasi berdasarkan tanggal sebenarnya. */
export function dayGroup(value: Date | string): string {
  const diff = daysAgo(value);
  if (diff <= 0) return 'Hari ini';
  if (diff === 1) return 'Kemarin';
  return 'Sebelumnya';
}

/** "Baru saja", "5 menit lalu", "3 jam lalu", "Kemarin", ... */
export function timeAgo(value: Date | string): string {
  const seconds = Math.max(0, (Date.now() - new Date(value).getTime()) / 1000);
  if (seconds < 60) return 'Baru saja';
  if (seconds < 3600) return `${Math.floor(seconds / 60)} menit lalu`;
  const diff = daysAgo(value);
  if (diff === 0) return `${Math.floor(seconds / 3600)} jam lalu`;
  if (diff === 1) return 'Kemarin';
  if (diff < 7) return `${diff} hari lalu`;
  return dayLabel(value);
}

export function planDayLabels(d: Date) {
  return {
    dayShort: DAY_SHORT[d.getDay()],
    dateNumber: String(d.getDate()),
    fullDateLabel: `${DAY_FULL[d.getDay()]}, ${d.getDate()} ${MONTH_FULL[d.getMonth()]}`,
  };
}

/**
 * Slot rencana hanya menyimpan label ("Rabu, 23 Desember"), jadi tahunnya dipulihkan
 * dari waktu rencana dibuat: dipilih tahun yang paling dekat dengan tanggal tersebut.
 */
export function dateFromPlanLabel(label: string, createdAt: Date | string): Date | null {
  const m = /(\d{1,2})\s+([A-Za-z]+)\s*$/.exec(label);
  if (!m) return null;
  const month = MONTH_FULL.findIndex((name) => name.toLowerCase() === m[2].toLowerCase());
  if (month < 0) return null;
  const created = new Date(createdAt);
  const candidates = [-1, 0, 1].map((offset) => new Date(created.getFullYear() + offset, month, Number(m[1])));
  return candidates.reduce((best, d) =>
    Math.abs(d.getTime() - created.getTime()) < Math.abs(best.getTime() - created.getTime()) ? d : best
  );
}
