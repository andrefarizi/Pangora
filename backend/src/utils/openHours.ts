const DAYS = ['minggu', 'senin', 'selasa', 'rabu', 'kamis', 'jumat', 'sabtu'];

interface Hours {
  open: number;
  close: number;
  openText: string;
  closeText: string;
}

function toMinutes(text: string): number | null {
  const m = /^(\d{1,2})[.:](\d{2})$/.exec(text.trim());
  return m ? Number(m[1]) * 60 + Number(m[2]) : null;
}

function coversDay(label: string, day: number): boolean {
  const text = label.toLowerCase();
  if (text.includes('setiap hari')) return true;
  const found = text.split(/[–—-]/).map((part) => DAYS.indexOf(part.trim()));
  if (found.some((i) => i < 0)) return false;
  if (found.length === 1) return found[0] === day;
  const [from, to] = found;
  return from <= to ? day >= from && day <= to : day >= from || day <= to;
}

function hoursForDay(w: any, day: number): Hours | null {
  const rows: unknown[] = Array.isArray(w.hours_json) ? w.hours_json : [];
  let range = `${w.open_time} – ${w.close_time}`;
  if (rows.length > 0) {
    const row = rows.find((r) => Array.isArray(r) && coversDay(String(r[0]), day)) as string[] | undefined;
    if (!row) return null;
    range = String(row[1]);
  }
  const [openText, closeText] = range.split(/[–—-]/).map((s) => s.trim());
  const open = toMinutes(openText || '');
  const close = toMinutes(closeText || '');
  if (open === null || close === null) return null;
  return { open, close, openText, closeText };
}

/**
 * Status buka dihitung dari jam operasional dan waktu sekarang.
 * Kolom is_open dipakai admin untuk menutup warung sementara.
 */
export function openInfo(w: any, now: Date = new Date()): { isOpen: boolean; openStatus: string } {
  if (w.is_open === false) return { isOpen: false, openStatus: 'Tutup sementara' };

  const minutes = now.getHours() * 60 + now.getMinutes();
  const day = now.getDay();

  // Warung yang tutup lewat tengah malam masih buka pada dini hari berikutnya.
  const yesterday = hoursForDay(w, (day + 6) % 7);
  if (yesterday && yesterday.close <= yesterday.open && minutes < yesterday.close) {
    return { isOpen: true, openStatus: `Buka sampai ${yesterday.closeText}` };
  }

  const today = hoursForDay(w, day);
  if (today) {
    const overnight = today.close <= today.open;
    if (minutes >= today.open && (overnight || minutes < today.close)) {
      return { isOpen: true, openStatus: `Buka sampai ${today.closeText}` };
    }
    if (minutes < today.open) return { isOpen: false, openStatus: `Buka hari ini ${today.openText}` };
  }

  for (let offset = 1; offset <= 7; offset++) {
    const next = hoursForDay(w, (day + offset) % 7);
    if (next) {
      const name = DAYS[(day + offset) % 7];
      const when = offset === 1 ? 'besok' : name.charAt(0).toUpperCase() + name.slice(1);
      return { isOpen: false, openStatus: `Buka ${when} ${next.openText}` };
    }
  }
  return { isOpen: false, openStatus: 'Tutup' };
}
