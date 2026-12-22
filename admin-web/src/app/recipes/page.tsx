'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import AdminShell from '@/components/AdminShell';
import { apiFetch, formatRp } from '@/lib/api';

const TABS = [
  { key: '', label: 'Semua' },
  { key: 'IN_REVIEW', label: 'Menunggu Tinjau' },
  { key: 'PUBLISHED', label: 'Terbit' },
  { key: 'REJECTED', label: 'Ditolak' },
  { key: 'DRAFT', label: 'Draf' },
];

export default function AdminRecipesPage() {
  const [status, setStatus] = useState('');
  const [q, setQ] = useState('');
  const [recipes, setRecipes] = useState<any[]>([]);

  useEffect(() => {
    const params = new URLSearchParams();
    if (status) params.set('status', status);
    if (q) params.set('q', q);
    apiFetch(`/admin/recipes?${params.toString()}`).then((r) => setRecipes(r.recipes || []));
  }, [status, q]);

  return (
    <AdminShell title="Antrean Moderasi Resep (A2)" subtitle="Periksa resep dari kreator sebelum tampil di Feed Komunitas.">
      <div className="flex flex-wrap items-center justify-between gap-4 mb-5">
        <div className="flex flex-wrap gap-2">
          {TABS.map((t) => (
            <button
              key={t.key}
              onClick={() => setStatus(t.key)}
              className={`px-3.5 py-2 rounded-xl text-xs font-semibold transition ${
                status === t.key ? 'bg-[#0A835D] text-white' : 'bg-white border border-[#DCE3DE] text-[#4B5851]'
              }`}
            >
              {t.label}
            </button>
          ))}
        </div>
        <input
          value={q}
          onChange={(e) => setQ(e.target.value)}
          placeholder="Cari judul resep atau kreator..."
          className="px-4 py-2 rounded-xl border border-[#DCE3DE] bg-white text-sm w-64"
        />
      </div>

      <div className="bg-white rounded-2xl border border-[#E7EBE8] overflow-x-auto">
        <table className="w-full text-sm">
          <thead>
            <tr className="text-left text-xs text-[#64746B] border-b border-[#ECEFED] bg-[#FAFBFA]">
              <th className="py-3 px-4">Judul Resep</th>
              <th className="py-3 px-4">Kreator</th>
              <th className="py-3 px-4">Estimasi / Porsi</th>
              <th className="py-3 px-4">Kalori</th>
              <th className="py-3 px-4">Status</th>
              <th className="py-3 px-4">Aksi</th>
            </tr>
          </thead>
          <tbody>
            {recipes.map((r) => (
              <tr key={r.id} className="border-b border-[#F3F5F4] last:border-0">
                <td className="py-3 px-4 font-semibold">{r.title}</td>
                <td className="py-3 px-4 text-[#64746B]">{r.author_name}</td>
                <td className="py-3 px-4">{formatRp(r.estimated_cost_per_serving)}</td>
                <td className="py-3 px-4">{r.calories_per_serving} kkal</td>
                <td className="py-3 px-4">
                  <StatusPill status={r.status} />
                </td>
                <td className="py-3 px-4">
                  <Link href={`/recipes/${r.id}`} className="text-xs font-semibold text-[#0A835D] hover:underline">
                    Tinjau (A3) →
                  </Link>
                </td>
              </tr>
            ))}
            {recipes.length === 0 && (
              <tr>
                <td colSpan={6} className="py-8 text-center text-[#64746B] text-sm">Tidak ada resep di kategori ini.</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </AdminShell>
  );
}

function StatusPill({ status }: { status: string }) {
  const map: Record<string, string> = {
    IN_REVIEW: 'bg-amber-100 text-amber-800',
    PUBLISHED: 'bg-[#D6F2E9] text-[#0A835D]',
    REJECTED: 'bg-red-100 text-red-700',
    DRAFT: 'bg-gray-100 text-gray-700',
  };
  return <span className={`px-2.5 py-1 rounded-full text-[11px] font-bold ${map[status] || map.DRAFT}`}>{status}</span>;
}
