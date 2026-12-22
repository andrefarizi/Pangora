'use client';

import { useEffect, useState } from 'react';
import AdminShell from '@/components/AdminShell';
import { apiFetch } from '@/lib/api';

export default function AdminReportsPage() {
  const [reports, setReports] = useState<any[]>([]);

  const load = () => apiFetch('/admin/reports').then((r) => setReports(r.reports || []));
  useEffect(() => { load(); }, []);

  const resolve = async (id: string, status: 'RESOLVED' | 'DISMISSED', hideComment: boolean) => {
    await apiFetch(`/admin/reports/${id}`, {
      method: 'PATCH',
      body: JSON.stringify({ status, hideComment, resolutionNote: status === 'RESOLVED' ? 'Ditindak moderator' : 'Tidak melanggar panduan' }),
    });
    load();
  };

  return (
    <AdminShell title="Laporan Komunitas (A4)" subtitle="Tindak lanjuti laporan komentar, recook, dan ulasan dari pengguna.">
      <div className="space-y-3">
        {reports.map((rep) => (
          <div key={rep.id} className="bg-white rounded-2xl p-5 border border-[#E7EBE8] flex flex-wrap items-center justify-between gap-4">
            <div className="space-y-1 max-w-xl">
              <div className="flex items-center gap-2">
                <span className="px-2 py-0.5 text-[10px] font-bold rounded-full bg-rose-100 text-rose-700">{rep.target_type}</span>
                <span className={`px-2 py-0.5 text-[10px] font-bold rounded-full ${rep.status === 'PENDING' ? 'bg-amber-100 text-amber-800' : 'bg-[#D6F2E9] text-[#0A835D]'}`}>
                  {rep.status}
                </span>
                <span className="text-xs text-[#64746B]">Pelapor: {rep.reporter_name || 'Pengguna'}</span>
              </div>
              <div className="text-sm font-semibold">{rep.reason}</div>
              <div className="text-xs text-[#64746B] bg-[#F8F9F8] px-3 py-2 rounded-lg">“{rep.target_preview}”</div>
            </div>
            {rep.status === 'PENDING' && (
              <div className="flex gap-2">
                <button
                  onClick={() => resolve(rep.id, 'RESOLVED', rep.target_type === 'COMMENT')}
                  className="px-3.5 py-2 rounded-xl bg-red-600 text-white text-xs font-semibold"
                >
                  Sembunyikan & Selesaikan
                </button>
                <button
                  onClick={() => resolve(rep.id, 'DISMISSED', false)}
                  className="px-3.5 py-2 rounded-xl border border-[#DCE3DE] text-xs font-semibold"
                >
                  Abaikan
                </button>
              </div>
            )}
          </div>
        ))}
      </div>
    </AdminShell>
  );
}
