export const API_URL =
  process.env.NEXT_PUBLIC_API_URL || 'http://localhost:3000/api/v1';

const API_ORIGIN = API_URL.replace(/\/api\/.*$/, '');

const KEYS = { token: 'pangora_admin_token', refresh: 'pangora_admin_refresh', user: 'pangora_admin_user' };

export type AdminRole = 'MODERATOR' | 'DATA_ADMIN' | 'SUPER_ADMIN';
export type AdminUser = { id: string; name: string; email: string; role: AdminRole };

export class ApiError extends Error {
  constructor(public status: number, message: string) {
    super(message);
  }
}

export function getAdminToken(): string | null {
  return typeof window === 'undefined' ? null : localStorage.getItem(KEYS.token);
}

export function getAdminUser(): AdminUser | null {
  if (typeof window === 'undefined') return null;
  try {
    return JSON.parse(localStorage.getItem(KEYS.user) || 'null');
  } catch {
    return null;
  }
}

export function saveAdminSession(tokens: { accessToken: string; refreshToken: string }, user: AdminUser) {
  localStorage.setItem(KEYS.token, tokens.accessToken);
  localStorage.setItem(KEYS.refresh, tokens.refreshToken);
  localStorage.setItem(KEYS.user, JSON.stringify(user));
}

export function clearAdminSession() {
  Object.values(KEYS).forEach((key) => localStorage.removeItem(key));
}

export async function logoutAdmin() {
  const refreshToken = localStorage.getItem(KEYS.refresh);
  // Gagal menghubungi server tidak boleh menahan admin keluar dari panel.
  await request('/auth/logout', { method: 'POST', body: JSON.stringify({ refreshToken }) }).catch(() => null);
  clearAdminSession();
}

async function request(path: string, options: RequestInit) {
  const token = getAdminToken();
  try {
    return await fetch(`${API_URL}${path}`, {
      ...options,
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Authorization: `Bearer ${token}` } : {}),
        ...((options.headers as Record<string, string>) || {}),
      },
    });
  } catch {
    throw new ApiError(0, 'Server tidak bisa dihubungi. Periksa koneksi, lalu coba lagi.');
  }
}

let refreshing: Promise<boolean> | null = null;

/** Permintaan yang gagal bersamaan berbagi satu penyegaran, karena token penyegar hanya berlaku sekali. */
function refreshSession(): Promise<boolean> {
  refreshing ??= (async () => {
    const refreshToken = localStorage.getItem(KEYS.refresh);
    if (!refreshToken) return false;
    const res = await request('/auth/refresh', { method: 'POST', body: JSON.stringify({ refreshToken }) });
    if (!res.ok) return false;
    const tokens = await res.json();
    localStorage.setItem(KEYS.token, tokens.accessToken);
    localStorage.setItem(KEYS.refresh, tokens.refreshToken);
    return true;
  })().finally(() => {
    refreshing = null;
  });
  return refreshing;
}

const FIELD_LABELS: Record<string, string> = {
  name: 'Nama',
  address: 'Alamat',
  title: 'Judul',
  subtitle: 'Subjudul',
  body: 'Isi pesan',
  ctaLabel: 'Teks tombol',
  avgPriceIdr: 'Harga',
  lowestPriceIdr: 'Harga termurah',
  defaultUnit: 'Satuan',
  caloriesPer100g: 'Kalori',
  proteinPer100g: 'Protein',
  carbsPer100g: 'Karbohidrat',
  fatPer100g: 'Lemak',
  targetDays: 'Jumlah hari',
  budgetCapIdr: 'Batas budget',
  hemat_threshold_idr: 'Ambang hemat',
  review_sla_hours: 'Batas waktu tinjauan',
  stale_price_days: 'Batas usia harga',
  estimatedCostPerServing: 'Estimasi biaya',
  caloriesPerServing: 'Kalori',
  proteinPerServing: 'Protein',
  email: 'Email',
  password: 'Kata sandi',
};

function errorMessage(status: number, json: any): string {
  if (Array.isArray(json?.details) && json.details.length > 0) {
    return json.details.map((d: any) => `${FIELD_LABELS[d.path] || d.path || 'Isian'} ${d.message}`).join('. ') + '.';
  }
  return json?.error || `Permintaan gagal (kode ${status}).`;
}

export async function apiFetch<T = any>(path: string, options: RequestInit = {}): Promise<T> {
  const isLogin = path.startsWith('/auth/login');
  let res = await request(path, options);
  if (res.status === 401 && !isLogin) {
    if (await refreshSession()) res = await request(path, options);
    if (res.status === 401) {
      clearAdminSession();
      window.location.href = '/login?berakhir=1';
      throw new ApiError(401, 'Sesimu berakhir. Silakan masuk lagi.');
    }
  }
  const json = await res.json().catch(() => null);
  if (!res.ok) throw new ApiError(res.status, errorMessage(res.status, json));
  return json as T;
}

export function photoUrl(path?: string | null): string | null {
  if (!path) return null;
  return path.startsWith('http') ? path : `${API_ORIGIN}${path.startsWith('/') ? '' : '/'}${path}`;
}

export function formatRp(n: number | string | undefined): string {
  return 'Rp' + Number(n || 0).toLocaleString('id-ID');
}

export function formatTime(value: string): string {
  return new Date(value).toLocaleString('id-ID', { dateStyle: 'medium', timeStyle: 'short' });
}
