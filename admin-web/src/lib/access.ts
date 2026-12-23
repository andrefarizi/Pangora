import { Carrot, ChefHat, Headset, LayoutDashboard, Megaphone, Settings, ShieldAlert, Store, Users } from 'lucide-react';
import type { AdminRole } from './api';

const ALL: AdminRole[] = ['MODERATOR', 'DATA_ADMIN', 'SUPER_ADMIN'];
const CONTENT: AdminRole[] = ['MODERATOR', 'SUPER_ADMIN'];
const DATA: AdminRole[] = ['DATA_ADMIN', 'SUPER_ADMIN'];

/** Modul panel dan peran yang boleh membukanya. Samakan dengan requireRoles di backend/src/routes/admin.ts. */
export const MODULES = [
  { href: '/', label: 'Ringkasan', icon: LayoutDashboard, roles: ALL },
  { href: '/recipes', label: 'Tinjauan Resep', icon: ChefHat, roles: CONTENT },
  { href: '/reports', label: 'Laporan', icon: ShieldAlert, roles: CONTENT },
  { href: '/users', label: 'Pengguna', icon: Users, roles: CONTENT },
  { href: '/warungs', label: 'Warung', icon: Store, roles: DATA },
  { href: '/ingredients', label: 'Bahan & Gizi', icon: Carrot, roles: DATA },
  { href: '/campaigns', label: 'Banner & Tantangan', icon: Megaphone, roles: CONTENT },
  { href: '/support', label: 'Broadcast & Tiket', icon: Headset, roles: CONTENT },
  { href: '/settings', label: 'Pengaturan & Log', icon: Settings, roles: ['SUPER_ADMIN'] as AdminRole[] },
];

export function canOpen(role: AdminRole | undefined, href: string): boolean {
  const target = MODULES.find((m) => (m.href === '/' ? href === '/' : href.startsWith(m.href)));
  return !!role && (!target || target.roles.includes(role));
}
