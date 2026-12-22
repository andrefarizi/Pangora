'use client';

import Link from 'next/link';
import { usePathname, useRouter } from 'next/navigation';
import { useEffect, useState } from 'react';
import {
  LayoutDashboard,
  ChefHat,
  ShieldAlert,
  Users,
  Store,
  Carrot,
  Megaphone,
  Headset,
  Settings,
  LogOut,
  Leaf,
} from 'lucide-react';
import { clearAdminSession, getAdminToken, getAdminUser } from '@/lib/api';

const NAV = [
  { href: '/', label: 'Ringkasan (A1)', icon: LayoutDashboard },
  { href: '/recipes', label: 'Antrean Resep (A2)', icon: ChefHat },
  { href: '/reports', label: 'Laporan (A4)', icon: ShieldAlert },
  { href: '/users', label: 'Pengguna (A5)', icon: Users },
  { href: '/warungs', label: 'Warung (A6)', icon: Store },
  { href: '/ingredients', label: 'Bahan & Gizi (A7)', icon: Carrot },
  { href: '/campaigns', label: 'Banner & Tantangan (A8)', icon: Megaphone },
  { href: '/support', label: 'Broadcast & Tiket (A9)', icon: Headset },
  { href: '/settings', label: 'Pengaturan & Log (A10)', icon: Settings },
];

export default function AdminShell({
  title,
  subtitle,
  children,
}: {
  title: string;
  subtitle?: string;
  children: React.ReactNode;
}) {
  const pathname = usePathname();
  const router = useRouter();
  const [adminUser, setAdminUser] = useState<{ name: string; email: string; role: string } | null>(null);

  useEffect(() => {
    const token = getAdminToken();
    const user = getAdminUser();
    if (!token || !user) {
      router.replace('/login');
      return;
    }
    setAdminUser(user);
  }, [router]);

  const handleLogout = () => {
    clearAdminSession();
    router.replace('/login');
  };

  return (
    <div className="min-h-screen flex bg-[#F8F7F3] text-[#141B17]">
      {/* Sidebar */}
      <aside className="w-64 shrink-0 bg-white border-r border-[#E7EBE8] flex flex-col sticky top-0 h-screen">
        <div className="p-5 flex items-center gap-3 border-b border-[#E7EBE8]">
          <div className="w-9 h-9 rounded-xl bg-[#0A835D] text-white flex items-center justify-center shadow-sm">
            <Leaf className="w-5 h-5" />
          </div>
          <div>
            <div className="font-bold text-base leading-tight text-[#141B17]">Pangora Admin</div>
            <div className="text-[11px] text-[#64746B]">Modul 13 · Panel RBAC</div>
          </div>
        </div>

        <nav className="flex-1 p-3 space-y-1 overflow-y-auto">
          {NAV.map((item) => {
            const active =
              item.href === '/' ? pathname === '/' : pathname.startsWith(item.href);
            const Icon = item.icon;
            return (
              <Link
                key={item.href}
                href={item.href}
                className={`flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm font-medium transition ${
                  active
                    ? 'bg-[#EAF8F3] text-[#0A835D] font-semibold'
                    : 'text-[#4B5851] hover:bg-[#F3F5F4]'
                }`}
              >
                <Icon className="w-4 h-4 shrink-0" />
                <span>{item.label}</span>
              </Link>
            );
          })}
        </nav>

        <div className="p-4 border-t border-[#E7EBE8] space-y-3">
          {adminUser && (
            <div className="px-2">
              <div className="text-sm font-semibold truncate">{adminUser.name}</div>
              <div className="text-xs text-[#64746B] truncate">{adminUser.email}</div>
              <span className="inline-block mt-1 px-2 py-0.5 text-[10px] font-bold rounded-full bg-[#D6F2E9] text-[#0A835D]">
                {adminUser.role}
              </span>
            </div>
          )}
          <button
            onClick={handleLogout}
            className="w-full flex items-center justify-center gap-2 px-3 py-2 rounded-xl text-sm font-medium text-red-600 hover:bg-red-50 transition"
          >
            <LogOut className="w-4 h-4" />
            Keluar
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <main className="flex-1 min-w-0">
        <header className="bg-white border-b border-[#E7EBE8] px-8 py-5 sticky top-0 z-10">
          <h1 className="text-xl font-bold text-[#141B17]">{title}</h1>
          {subtitle && <p className="text-sm text-[#64746B] mt-0.5">{subtitle}</p>}
        </header>
        <div className="p-8 max-w-[1200px]">{children}</div>
      </main>
    </div>
  );
}
