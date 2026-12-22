export const API_URL =
  process.env.NEXT_PUBLIC_API_URL || 'http://localhost:3000/api/v1';

export function getAdminToken(): string | null {
  if (typeof window === 'undefined') return null;
  return localStorage.getItem('pangora_admin_token');
}

export function getAdminUser(): { name: string; email: string; role: string } | null {
  if (typeof window === 'undefined') return null;
  const raw = localStorage.getItem('pangora_admin_user');
  if (!raw) return null;
  try {
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

export function saveAdminSession(token: string, user: { name: string; email: string; role: string }) {
  localStorage.setItem('pangora_admin_token', token);
  localStorage.setItem('pangora_admin_user', JSON.stringify(user));
}

export function clearAdminSession() {
  localStorage.removeItem('pangora_admin_token');
  localStorage.removeItem('pangora_admin_user');
}

export async function apiFetch<T = any>(path: string, options: RequestInit = {}): Promise<T> {
  const token = getAdminToken();
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...((options.headers as Record<string, string>) || {}),
  };
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  const res = await fetch(`${API_URL}${path}`, { ...options, headers });
  const text = await res.text();
  let json: any = null;
  try {
    json = text ? JSON.parse(text) : {};
  } catch {
    json = { raw: text };
  }
  if (!res.ok) {
    if (res.status === 401 && typeof window !== 'undefined' && !path.includes('/auth/login')) {
      clearAdminSession();
      window.location.href = '/login';
    }
    throw new Error(json?.error || `HTTP ${res.status}`);
  }
  return json as T;
}

export function formatRp(n: number | string | undefined): string {
  const num = Number(n || 0);
  return 'Rp' + num.toLocaleString('id-ID');
}
