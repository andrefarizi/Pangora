'use client';

import { useState } from 'react';
import { Trash2 } from 'lucide-react';
import AdminShell from '@/components/AdminShell';
import { DataState, Field, inputClass, primaryButton, useFeedback } from '@/components/ui';
import { apiFetch, formatRp } from '@/lib/api';
import { useAdminData } from '@/lib/useAdminData';

const ROUTES: Record<string, string> = {
  'user/recipes': 'Resep komunitas',
  'user/search': 'Pencarian menu',
  'user/scan_guide': 'Scan bahan',
  'user/achievements': 'Pencapaian',
  'user/budget_monitor': 'Budget',
  'user/meal_plan': 'Rencana makan',
  'user/warung_map': 'Peta warung',
};

function Toggle({ on, onClick, name }: { on: boolean; onClick: () => void; name: string }) {
  return (
    <button
      role="switch"
      aria-checked={on}
      aria-label={name}
      onClick={onClick}
      className={`relative w-10 h-6 rounded-full shrink-0 transition ${on ? 'bg-[#0A835D]' : 'bg-gray-300'}`}
    >
      <span className={`absolute top-1 left-1 w-4 h-4 rounded-full bg-white transition-transform ${on ? 'translate-x-4' : ''}`} />
    </button>
  );
}

const EMPTY_BANNER = { title: '', subtitle: '', ctaLabel: '', targetRoute: 'user/recipes' };
const EMPTY_CHALLENGE = { title: '', targetDays: '7', budgetCapIdr: '150000' };

export default function AdminCampaignsPage() {
  const bannerData = useAdminData('/admin/banners');
  const challengeData = useAdminData('/admin/challenges');
  const { confirm, notify } = useFeedback();
  const [banner, setBanner] = useState(EMPTY_BANNER);
  const [challenge, setChallenge] = useState(EMPTY_CHALLENGE);
  const [busy, setBusy] = useState(false);
  const banners: any[] = bannerData.data?.banners || [];
  const challenges: any[] = challengeData.data?.challenges || [];

  const run = async (work: () => Promise<string>) => {
    if (busy) return;
    setBusy(true);
    try {
      notify(await work());
    } catch (err: any) {
      notify(err.message, true);
    } finally {
      setBusy(false);
    }
  };

  const addBanner = (e: React.FormEvent) => {
    e.preventDefault();
    run(async () => {
      await apiFetch('/admin/banners', { method: 'POST', body: JSON.stringify(banner) });
      setBanner(EMPTY_BANNER);
      await bannerData.reload();
      return 'Banner ditambahkan dan langsung tampil di Beranda.';
    });
  };

  const addChallenge = (e: React.FormEvent) => {
    e.preventDefault();
    run(async () => {
      await apiFetch('/admin/challenges', {
        method: 'POST',
        body: JSON.stringify({ title: challenge.title, targetDays: Number(challenge.targetDays), budgetCapIdr: Number(challenge.budgetCapIdr), isActive: false }),
      });
      setChallenge(EMPTY_CHALLENGE);
      await challengeData.reload();
      return 'Tantangan ditambahkan. Aktifkan kalau sudah siap dipakai.';
    });
  };

  const toggleBanner = (b: any) =>
    run(async () => {
      await apiFetch(`/admin/banners/${b.id}`, { method: 'PATCH', body: JSON.stringify({ isActive: !b.is_active }) });
      await bannerData.reload();
      return b.is_active ? 'Banner disembunyikan dari Beranda.' : 'Banner tampil di Beranda.';
    });

  const toggleChallenge = (c: any) =>
    confirm({
      title: c.is_active ? 'Hentikan tantangan?' : 'Aktifkan tantangan?',
      message: c.is_active ? 'Aplikasi tidak menampilkan tantangan mingguan sampai ada yang diaktifkan.' : `"${c.title}" menggantikan tantangan yang sedang berjalan untuk semua pengguna.`,
      confirmText: c.is_active ? 'Hentikan' : 'Aktifkan',
      danger: c.is_active,
      action: async () => {
        await apiFetch(`/admin/challenges/${c.id}`, { method: 'PATCH', body: JSON.stringify({ isActive: !c.is_active }) });
        await challengeData.reload();
        return c.is_active ? 'Tantangan dihentikan.' : 'Tantangan diaktifkan.';
      },
    });

  const removeBanner = (b: any) =>
    confirm({
      title: 'Hapus banner?',
      message: `"${b.title}" dihapus permanen. Untuk menyembunyikan sementara, matikan saja.`,
      confirmText: 'Hapus',
      danger: true,
      action: async () => {
        await apiFetch(`/admin/banners/${b.id}`, { method: 'DELETE' });
        await bannerData.reload();
        return 'Banner dihapus.';
      },
    });

  return (
    <AdminShell title="Banner & Tantangan" subtitle="Promosi di Beranda dan tantangan mingguan di aplikasi.">
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 items-start">
        <section className="bg-white rounded-2xl p-6 border border-[#E7EBE8] space-y-5">
          <h2 className="font-bold">Banner Beranda</h2>
          <DataState loading={bannerData.loading} error={bannerData.error} empty={banners.length === 0} emptyText="Belum ada banner." onRetry={bannerData.reload}>
            <div className="space-y-2">
              {banners.map((b) => (
                <div key={b.id} className="p-3.5 rounded-xl border border-[#E7EBE8] flex items-center gap-3">
                  <div className="flex-1 min-w-0">
                    <div className="font-semibold text-sm">{b.title}</div>
                    <div className="text-xs text-[#64746B]">{b.subtitle}</div>
                    <div className="text-xs text-[#64746B] mt-0.5">Tombol &quot;{b.cta_label}&quot; ke {ROUTES[b.target_route] || b.target_route}</div>
                  </div>
                  <Toggle on={b.is_active} onClick={() => toggleBanner(b)} name={`Tampilkan ${b.title}`} />
                  <button onClick={() => removeBanner(b)} aria-label={`Hapus ${b.title}`} className="p-1.5 text-red-600 hover:bg-red-50 rounded-lg"><Trash2 className="w-4 h-4" /></button>
                </div>
              ))}
            </div>
          </DataState>
          <form onSubmit={addBanner} className="space-y-3 pt-4 border-t border-[#ECEFED]">
            <h3 className="text-sm font-semibold">Banner baru</h3>
            <Field label="Judul"><input required minLength={2} maxLength={60} value={banner.title} onChange={(e) => setBanner({ ...banner, title: e.target.value })} className={inputClass} /></Field>
            <Field label="Subjudul"><input maxLength={120} value={banner.subtitle} onChange={(e) => setBanner({ ...banner, subtitle: e.target.value })} className={inputClass} /></Field>
            <div className="grid grid-cols-2 gap-3">
              <Field label="Teks tombol"><input required minLength={2} maxLength={20} placeholder="Mis. Lihat" value={banner.ctaLabel} onChange={(e) => setBanner({ ...banner, ctaLabel: e.target.value })} className={inputClass} /></Field>
              <Field label="Membuka halaman">
                <select value={banner.targetRoute} onChange={(e) => setBanner({ ...banner, targetRoute: e.target.value })} className={inputClass}>
                  {Object.entries(ROUTES).map(([route, name]) => <option key={route} value={route}>{name}</option>)}
                </select>
              </Field>
            </div>
            <button type="submit" disabled={busy} className={primaryButton}>Tambah banner</button>
          </form>
        </section>

        <section className="bg-white rounded-2xl p-6 border border-[#E7EBE8] space-y-5">
          <div>
            <h2 className="font-bold">Tantangan mingguan</h2>
            <p className="text-xs text-[#64746B] mt-0.5">Aplikasi menampilkan satu tantangan pada satu waktu.</p>
          </div>
          <DataState loading={challengeData.loading} error={challengeData.error} empty={challenges.length === 0} emptyText="Belum ada tantangan." onRetry={challengeData.reload}>
            <div className="space-y-2">
              {challenges.map((c) => (
                <div key={c.id} className="p-3.5 rounded-xl border border-[#E7EBE8] flex items-center gap-3">
                  <div className="flex-1 min-w-0">
                    <div className="font-semibold text-sm">{c.title}</div>
                    <div className="text-xs text-[#64746B]">{c.target_days} hari · batas {formatRp(c.budget_cap_idr)}</div>
                  </div>
                  <Toggle on={c.is_active} onClick={() => toggleChallenge(c)} name={`Aktifkan ${c.title}`} />
                </div>
              ))}
            </div>
          </DataState>
          <form onSubmit={addChallenge} className="space-y-3 pt-4 border-t border-[#ECEFED]">
            <h3 className="text-sm font-semibold">Tantangan baru</h3>
            <Field label="Judul"><input required minLength={3} maxLength={80} value={challenge.title} onChange={(e) => setChallenge({ ...challenge, title: e.target.value })} className={inputClass} /></Field>
            <div className="grid grid-cols-2 gap-3">
              <Field label="Jumlah hari"><input required type="number" min={1} max={30} value={challenge.targetDays} onChange={(e) => setChallenge({ ...challenge, targetDays: e.target.value })} className={inputClass} /></Field>
              <Field label="Batas budget (Rp)"><input required type="number" min={10000} value={challenge.budgetCapIdr} onChange={(e) => setChallenge({ ...challenge, budgetCapIdr: e.target.value })} className={inputClass} /></Field>
            </div>
            <button type="submit" disabled={busy} className={primaryButton}>Tambah tantangan</button>
          </form>
        </section>
      </div>
    </AdminShell>
  );
}
