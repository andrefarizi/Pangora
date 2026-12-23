'use client';

import Link from 'next/link';
import { usePathname, useRouter } from 'next/navigation';
import { useEffect, useState } from 'react';
import { Leaf, LogOut, Menu, X } from 'lucide-react';
import { canOpen, MODULES } from '@/lib/access';
import { AdminUser, getAdminToken, getAdminUser, logoutAdmin } from '@/lib/api';
import { Pill } from './ui';

export default function AdminShell({ title, subtitle, children }: { title: string; subtitle?: string; children: React.ReactNode }) {
  const pathname = usePathname();
  const router = useRouter();
  const [adminUser, setAdminUser] = useState<AdminUser | null>(null);
  const [menuOpen, setMenuOpen] = useState(false);
  const [leaving, setLeaving] = useState(false);

  useEffect(() => {
    const user = getAdminUser();
    if (!getAdminToken() || !user) {
      router.replace('/login');
      return;
    }
    setAdminUser(user);
  }, [router]);

  const handleLogout = async () => {
    setLeaving(true);
    await logoutAdmin();
    router.replace('/login');
  };

  // Tanpa sesi, isi halaman tidak boleh sempat terlihat sebelum pindah ke halaman masuk.
  if (!adminUser) return <div className="min-h-screen bg-[#F8F7F3]" />;

  return (
    <div className="min-h-screen lg:flex bg-[#F8F7F3] text-[#141B17]">
      {menuOpen && <div className="fixed inset-0 bg-black/40 z-30 lg:hidden" onClick={() => setMenuOpen(false)} />}
      <aside
        className={`fixed inset-y-0 left-0 z-40 w-64 shrink-0 bg-white border-r border-[#E7EBE8] flex flex-col transition-transform lg:sticky lg:top-0 lg:h-screen lg:translate-x-0 lg:visible ${
          menuOpen ? 'translate-x-0' : '-translate-x-full invisible'
        }`}
      >
        <div className="p-5 flex items-center gap-3 border-b border-[#E7EBE8]">
          <div className="w-9 h-9 rounded-xl bg-[#0A835D] text-white flex items-center justify-center shadow-sm">
            <Leaf className="w-5 h-5" />
          </div>
          <div className="font-bold text-base leading-tight flex-1">Pangora Admin</div>
          <button onClick={() => setMenuOpen(false)} aria-label="Tutup menu" className="lg:hidden p-1">
            <X className="w-5 h-5" />
          </button>
        </div>

        <nav className="flex-1 p-3 space-y-1 overflow-y-auto">
          {MODULES.filter((m) => m.roles.includes(adminUser.role)).map((item) => {
            const active = item.href === '/' ? pathname === '/' : pathname.startsWith(item.href);
            const Icon = item.icon;
            return (
              <Link
                key={item.href}
                href={item.href}
                aria-current={active ? 'page' : undefined}
                className={`flex items-center gap-3 px-3 py-2.5 rounded-xl text-sm transition ${
                  active ? 'bg-[#EAF8F3] text-[#0A835D] font-semibold' : 'text-[#4B5851] font-medium hover:bg-[#F3F5F4]'
                }`}
              >
                <Icon className="w-4 h-4 shrink-0" />
                <span>{item.label}</span>
              </Link>
            );
          })}
        </nav>

        <div className="p-4 border-t border-[#E7EBE8] space-y-3">
          <div className="px-2">
            <div className="text-sm font-semibold truncate">{adminUser.name}</div>
            <div className="text-xs text-[#64746B] truncate mb-1">{adminUser.email}</div>
            <Pill code={adminUser.role} />
          </div>
          <button
            onClick={handleLogout}
            disabled={leaving}
            className="w-full flex items-center justify-center gap-2 px-3 py-2 rounded-xl text-sm font-medium text-red-600 hover:bg-red-50 transition disabled:opacity-50"
          >
            <LogOut className="w-4 h-4" />
            Keluar
          </button>
        </div>
      </aside>

      <main className="flex-1 min-w-0">
        <header className="bg-white border-b border-[#E7EBE8] px-4 sm:px-8 py-4 sm:py-5 sticky top-0 z-10 flex items-start gap-3">
          <button onClick={() => setMenuOpen(true)} aria-label="Buka menu" className="lg:hidden p-1 mt-0.5">
            <Menu className="w-5 h-5" />
          </button>
          <div className="min-w-0">
            <h1 className="text-xl font-bold break-words">{title}</h1>
            {subtitle && <p className="text-sm text-[#64746B] mt-0.5">{subtitle}</p>}
          </div>
        </header>
        <div className="p-4 sm:p-8 max-w-[1200px]">
          {canOpen(adminUser.role, pathname) ? children : (
            <div className="bg-white border border-[#E7EBE8] rounded-2xl p-8 text-center text-sm text-[#64746B]">
              Halaman ini tidak termasuk tugas peranmu. Pilih menu lain di samping.
            </div>
          )}
        </div>
      </main>
    </div>
  );
}
