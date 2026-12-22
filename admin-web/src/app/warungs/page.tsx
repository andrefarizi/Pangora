'use client';

import { useEffect, useState } from 'react';
import AdminShell from '@/components/AdminShell';
import { apiFetch, formatRp } from '@/lib/api';

export default function AdminWarungsPage() {
  const [tab, setTab] = useState<'warungs' | 'proposals'>('warungs');
  const [warungs, setWarungs] = useState<any[]>([]);
  const [proposals, setProposals] = useState<any[]>([]);

  const load = () => {
    apiFetch('/admin/warungs').then((r) => setWarungs(r.warungs || []));
    apiFetch('/admin/warung-proposals').then((r) => setProposals(r.proposals || []));
  };
  useEffect(() => { load(); }, []);

  const markSurveyed = async (id: string) => {
    await apiFetch(`/admin/warungs/${id}`, { method: 'PATCH', body: JSON.stringify({ markSurveyed: true }) });
    load();
  };

  const reviewProposal = async (id: string, status: 'APPROVED' | 'REJECTED') => {
    await apiFetch(`/admin/warung-proposals/${id}`, { method: 'PATCH', body: JSON.stringify({ status }) });
    load();
  };

  return (
    <AdminShell title="Warung & Survei Harga (A6)" subtitle="Kelola daftar warung hemat USU, tanda harga usang (>30 hari), dan usulan pengguna.">
      <div className="flex gap-2 mb-5">
        <button onClick={() => setTab('warungs')} className={`px-4 py-2 rounded-xl text-xs font-semibold ${tab === 'warungs' ? 'bg-[#0A835D] text-white' : 'bg-white border border-[#DCE3DE]'}`}>
          Daftar Warung ({warungs.length})
        </button>
        <button onClick={() => setTab('proposals')} className={`px-4 py-2 rounded-xl text-xs font-semibold ${tab === 'proposals' ? 'bg-[#0A835D] text-white' : 'bg-white border border-[#DCE3DE]'}`}>
          Usulan Baru ({proposals.filter((p) => p.status === 'PENDING').length})
        </button>
      </div>

      {tab === 'warungs' ? (
        <div className="bg-white rounded-2xl border border-[#E7EBE8] overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs text-[#64746B] border-b border-[#ECEFED] bg-[#FAFBFA]">
                <th className="py-3 px-4">Warung</th>
                <th className="py-3 px-4">Area</th>
                <th className="py-3 px-4">Termurah</th>
                <th className="py-3 px-4">Menu</th>
                <th className="py-3 px-4">Usia Harga</th>
                <th className="py-3 px-4">Aksi</th>
              </tr>
            </thead>
            <tbody>
              {warungs.map((w) => {
                const stale = Number(w.price_age_days || 0) >= 30;
                return (
                  <tr key={w.id} className="border-b border-[#F3F5F4] last:border-0">
                    <td className="py-3 px-4">
                      <div className="font-semibold">{w.name}</div>
                      <div className="text-xs text-[#64746B]">{w.address}</div>
                    </td>
                    <td className="py-3 px-4 text-xs">{w.area_tag}</td>
                    <td className="py-3 px-4 font-semibold">{formatRp(w.lowest_price_idr)}</td>
                    <td className="py-3 px-4">{w.menu_count}</td>
                    <td className="py-3 px-4">
                      <span className={`px-2 py-0.5 rounded-full text-[11px] font-bold ${stale ? 'bg-amber-100 text-amber-800' : 'bg-[#D6F2E9] text-[#0A835D]'}`}>
                        {w.price_age_days} hari {stale ? '(Usang)' : ''}
                      </span>
                    </td>
                    <td className="py-3 px-4">
                      <button onClick={() => markSurveyed(w.id)} className="text-xs font-semibold text-[#0A835D] hover:underline">
                        Tandai Disurvei
                      </button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      ) : (
        <div className="space-y-3">
          {proposals.map((p) => (
            <div key={p.id} className="bg-white rounded-2xl p-5 border border-[#E7EBE8] flex flex-wrap justify-between items-center gap-4">
              <div>
                <div className="font-bold text-sm">{p.warung_name} <span className="text-xs font-semibold text-[#0A835D] ml-2">{p.status}</span></div>
                <div className="text-xs text-[#64746B]">{p.address} · {p.area_tag} · {formatRp(p.suggested_price_idr)}</div>
                <div className="text-xs mt-1">Contoh menu: {p.menu_sample}</div>
              </div>
              {p.status === 'PENDING' && (
                <div className="flex gap-2">
                  <button onClick={() => reviewProposal(p.id, 'APPROVED')} className="px-3.5 py-2 rounded-xl bg-[#0A835D] text-white text-xs font-semibold">Setujui & Tambahkan</button>
                  <button onClick={() => reviewProposal(p.id, 'REJECTED')} className="px-3.5 py-2 rounded-xl border border-red-300 text-red-600 text-xs font-semibold">Tolak</button>
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </AdminShell>
  );
}
