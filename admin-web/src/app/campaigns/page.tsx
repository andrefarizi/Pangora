'use client';

import { useEffect, useState } from 'react';
import AdminShell from '@/components/AdminShell';
import { apiFetch, formatRp } from '@/lib/api';

export default function AdminCampaignsPage() {
  const [banners, setBanners] = useState<any[]>([]);
  const [challenges, setChallenges] = useState<any[]>([]);
  const [bTitle, setBTitle] = useState('');
  const [bSub, setBSub] = useState('');

  const load = () => {
    apiFetch('/admin/banners').then((r) => setBanners(r.banners || []));
    apiFetch('/admin/challenges').then((r) => setChallenges(r.challenges || []));
  };
  useEffect(() => { load(); }, []);

  const addBanner = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!bTitle.trim()) return;
    await apiFetch('/admin/banners', { method: 'POST', body: JSON.stringify({ title: bTitle, subtitle: bSub }) });
    setBTitle('');
    setBSub('');
    load();
  };

  const toggleBanner = async (b: any) => {
    await apiFetch(`/admin/banners/${b.id}`, { method: 'PATCH', body: JSON.stringify({ isActive: !b.is_active }) });
    load();
  };

  const toggleChallenge = async (c: any) => {
    await apiFetch(`/admin/challenges/${c.id}`, { method: 'PATCH', body: JSON.stringify({ isActive: !c.is_active }) });
    load();
  };

  return (
    <AdminShell title="Banner Beranda & Tantangan Mingguan (A8)" subtitle="Atur konten promosi yang tampil di Beranda dan halaman Pencapaian aplikasi Android.">
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8] space-y-4">
          <h2 className="font-bold">Banner Beranda</h2>
          <form onSubmit={addBanner} className="space-y-2">
            <input value={bTitle} onChange={(e) => setBTitle(e.target.value)} placeholder="Judul banner" className="w-full px-3 py-2 rounded-xl border border-[#DCE3DE] text-sm" />
            <input value={bSub} onChange={(e) => setBSub(e.target.value)} placeholder="Subjudul singkat" className="w-full px-3 py-2 rounded-xl border border-[#DCE3DE] text-sm" />
            <button type="submit" className="px-4 py-2 rounded-xl bg-[#0A835D] text-white text-xs font-semibold">Tambah Banner</button>
          </form>
          <div className="space-y-2 pt-2">
            {banners.map((b) => (
              <div key={b.id} className="p-3.5 rounded-xl border border-[#E7EBE8] flex items-center justify-between gap-3">
                <div>
                  <div className="font-semibold text-sm">{b.title}</div>
                  <div className="text-xs text-[#64746B]">{b.subtitle}</div>
                </div>
                <button
                  onClick={() => toggleBanner(b)}
                  className={`px-3 py-1 rounded-full text-[11px] font-bold ${b.is_active ? 'bg-[#D6F2E9] text-[#0A835D]' : 'bg-gray-100 text-gray-600'}`}
                >
                  {b.is_active ? 'Aktif' : 'Nonaktif'}
                </button>
              </div>
            ))}
          </div>
        </div>

        <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8] space-y-4">
          <h2 className="font-bold">Tantangan Mingguan</h2>
          <div className="space-y-2">
            {challenges.map((c) => (
              <div key={c.id} className="p-4 rounded-xl border border-[#E7EBE8] flex items-center justify-between gap-3">
                <div>
                  <div className="font-semibold text-sm">{c.title}</div>
                  <div className="text-xs text-[#64746B]">{c.target_days} hari · Batas {formatRp(c.budget_cap_idr)}</div>
                </div>
                <button
                  onClick={() => toggleChallenge(c)}
                  className={`px-3 py-1 rounded-full text-[11px] font-bold ${c.is_active ? 'bg-[#D6F2E9] text-[#0A835D]' : 'bg-gray-100 text-gray-600'}`}
                >
                  {c.is_active ? 'Aktif' : 'Nonaktif'}
                </button>
              </div>
            ))}
          </div>
        </div>
      </div>
    </AdminShell>
  );
}
