'use client';

import Link from 'next/link';
import { useState } from 'react';
import AdminShell from '@/components/AdminShell';
import { DataState, inputClass, Pill } from '@/components/ui';
import { formatRp } from '@/lib/api';
import { useAdminData, useDebounced } from '@/lib/useAdminData';

const TABS = [
  { key: 'IN_REVIEW', label: 'Menunggu tinjauan' },
  { key: 'PUBLISHED', label: 'Terbit' },
  { key: 'REJECTED', label: 'Ditolak' },
  { key: 'DRAFT', label: 'Draf' },
  { key: '', label: 'Semua' },
];

export default function AdminRecipesPage() {
  const [status, setStatus] = useState('IN_REVIEW');
  const [q, setQ] = useState('');
  const search = useDebounced(q.trim());
  const params = new URLSearchParams();
  if (status) params.set('status', status);
  if (search) params.set('q', search);
  const { data, error, loading, reload } = useAdminData(`/admin/recipes?${params}`);
  const recipes: any[] = data?.recipes || [];

  return (
    <AdminShell title="Tinjauan Resep" subtitle="Periksa resep kreator sebelum tampil di Komunitas.">
      <div className="flex flex-wrap items-center justify-between gap-4 mb-5">
        <div className="flex flex-wrap gap-2">
          {TABS.map((t) => (
            <button
              key={t.key}
              onClick={() => setStatus(t.key)}
              aria-pressed={status === t.key}
              className={`px-3.5 py-2 rounded-xl text-xs font-semibold border transition ${
                status === t.key ? 'bg-[#0A835D] border-[#0A835D] text-white' : 'bg-white border-[#DCE3DE] text-[#4B5851]'
              }`}
            >
              {t.label}
            </button>
          ))}
        </div>
        <div className="w-full sm:w-64">
          <input value={q} onChange={(e) => setQ(e.target.value)} aria-label="Cari resep" placeholder="Cari judul resep atau kreator..." className={inputClass} />
        </div>
      </div>

      <DataState
        loading={loading}
        error={error}
        empty={recipes.length === 0}
        emptyText={search ? `Tidak ada resep yang cocok dengan "${search}".` : status === 'IN_REVIEW' ? 'Semua resep sudah ditinjau.' : 'Belum ada resep di sini.'}
        onRetry={reload}
      >
        <div className="bg-white rounded-2xl border border-[#E7EBE8] overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs text-[#64746B] border-b border-[#ECEFED] bg-[#FAFBFA]">
                <th className="py-3 px-4">Judul resep</th>
                <th className="py-3 px-4">Kreator</th>
                <th className="py-3 px-4">Biaya per porsi</th>
                <th className="py-3 px-4">Kalori</th>
                <th className="py-3 px-4">Status</th>
                <th className="py-3 px-4"><span className="sr-only">Aksi</span></th>
              </tr>
            </thead>
            <tbody>
              {recipes.map((r) => (
                <tr key={r.id} className="border-b border-[#F3F5F4] last:border-0">
                  <td className="py-3 px-4 font-semibold">{r.title}</td>
                  <td className="py-3 px-4 text-[#64746B]">{r.author_name}</td>
                  <td className="py-3 px-4">{formatRp(r.estimated_cost_per_serving)}</td>
                  <td className="py-3 px-4 whitespace-nowrap">{r.calories_per_serving} kkal</td>
                  <td className="py-3 px-4"><Pill code={r.status} /></td>
                  <td className="py-3 px-4 text-right">
                    <Link href={`/recipes/${r.id}`} className="text-xs font-semibold text-[#0A835D] hover:underline">
                      {r.status === 'IN_REVIEW' ? 'Tinjau' : 'Lihat'}
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </DataState>
    </AdminShell>
  );
}
