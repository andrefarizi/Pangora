'use client';

import { useEffect, useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import { CheckCircle2, XCircle, ArrowLeft } from 'lucide-react';
import Link from 'next/link';
import AdminShell from '@/components/AdminShell';
import { apiFetch, formatRp } from '@/lib/api';

export default function AdminRecipeReviewPage() {
  const params = useParams();
  const router = useRouter();
  const id = String(params.id);
  const [data, setData] = useState<any>(null);
  const [cost, setCost] = useState(6000);
  const [calories, setCalories] = useState(420);
  const [protein, setProtein] = useState(20);
  const [reason, setReason] = useState('');
  const [msg, setMsg] = useState('');

  useEffect(() => {
    apiFetch(`/admin/recipes/${id}`).then((res) => {
      setData(res);
      setCost(res.recipe.estimated_cost_per_serving);
      setCalories(res.recipe.calories_per_serving);
      setProtein(res.recipe.protein_per_serving);
    });
  }, [id]);

  const submitDecision = async (decision: 'APPROVE' | 'REJECT') => {
    const res = await apiFetch(`/admin/recipes/${id}/review`, {
      method: 'PATCH',
      body: JSON.stringify({
        decision,
        rejectionReason: decision === 'REJECT' ? reason || 'Perlu perbaikan data atau foto.' : undefined,
        estimatedCostPerServing: Number(cost),
        caloriesPerServing: Number(calories),
        proteinPerServing: Number(protein),
      }),
    });
    setMsg(res.message);
    setTimeout(() => router.push('/recipes'), 800);
  };

  if (!data) {
    return (
      <AdminShell title="Tinjauan Detail Resep (A3)">
        <div className="text-sm text-[#64746B]">Memuat detail resep...</div>
      </AdminShell>
    );
  }

  const r = data.recipe;

  return (
    <AdminShell title={`Tinjau Resep: ${r.title} (A3)`} subtitle={`Oleh ${r.author_name} (${r.author_email}) · Status: ${r.status}`}>
      <Link href="/recipes" className="inline-flex items-center gap-1.5 text-xs font-semibold text-[#0A835D] mb-4">
        <ArrowLeft className="w-4 h-4" /> Kembali ke Antrean
      </Link>

      {msg && (
        <div className="mb-4 px-4 py-3 rounded-xl bg-[#EAF8F3] border border-[#0A835D]/30 text-[#0A835D] text-sm font-semibold">
          {msg}
        </div>
      )}

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-5">
          <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8]">
            <h3 className="font-bold mb-2">Deskripsi & Info</h3>
            <p className="text-sm text-[#4B5851] mb-4">{r.short_story}</p>
            <div className="flex flex-wrap gap-3 text-xs">
              <span className="px-3 py-1.5 rounded-lg bg-[#F3F5F4] font-semibold">Kategori: {r.category}</span>
              <span className="px-3 py-1.5 rounded-lg bg-[#F3F5F4] font-semibold">Waktu: {r.cook_time_minutes} mnt</span>
              <span className="px-3 py-1.5 rounded-lg bg-[#F3F5F4] font-semibold">Porsi: {r.servings}</span>
              <span className="px-3 py-1.5 rounded-lg bg-[#F3F5F4] font-semibold">Alat: {r.cook_tool}</span>
            </div>
          </div>

          <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8]">
            <h3 className="font-bold mb-3">Daftar Bahan ({data.ingredients.length})</h3>
            <ul className="space-y-2 text-sm">
              {data.ingredients.map((i: any) => (
                <li key={i.id} className="flex justify-between py-1.5 border-b border-[#F3F5F4] last:border-0">
                  <span>{i.name} — <span className="text-[#64746B]">{i.amount_label}</span></span>
                  <span className="font-semibold">{formatRp(i.estimated_price_idr)}</span>
                </li>
              ))}
            </ul>
          </div>

          <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8]">
            <h3 className="font-bold mb-3">Langkah Memasak ({data.steps.length})</h3>
            <ol className="space-y-3 text-sm">
              {data.steps.map((s: any) => (
                <li key={s.id} className="flex gap-3">
                  <span className="w-6 h-6 shrink-0 rounded-full bg-[#0A835D] text-white text-xs font-bold flex items-center justify-center">{s.step_number}</span>
                  <span>{s.instruction}</span>
                </li>
              ))}
            </ol>
          </div>
        </div>

        {/* Correction & Decision Panel */}
        <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8] h-fit space-y-4">
          <h3 className="font-bold">Koreksi Gizi & Harga</h3>
          <div>
            <label className="text-xs font-semibold text-[#4B5851]">Estimasi Biaya / Porsi (Rp)</label>
            <input type="number" value={cost} onChange={(e) => setCost(Number(e.target.value))} className="mt-1 w-full px-3 py-2 rounded-xl border border-[#DCE3DE] text-sm" />
          </div>
          <div>
            <label className="text-xs font-semibold text-[#4B5851]">Kalori / Porsi (kkal)</label>
            <input type="number" value={calories} onChange={(e) => setCalories(Number(e.target.value))} className="mt-1 w-full px-3 py-2 rounded-xl border border-[#DCE3DE] text-sm" />
          </div>
          <div>
            <label className="text-xs font-semibold text-[#4B5851]">Protein / Porsi (g)</label>
            <input type="number" value={protein} onChange={(e) => setProtein(Number(e.target.value))} className="mt-1 w-full px-3 py-2 rounded-xl border border-[#DCE3DE] text-sm" />
          </div>
          <div>
            <label className="text-xs font-semibold text-[#4B5851]">Alasan Penolakan (jika ditolak)</label>
            <textarea value={reason} onChange={(e) => setReason(e.target.value)} rows={3} placeholder="Misal: Foto kurang jelas / harga tidak sesuai" className="mt-1 w-full px-3 py-2 rounded-xl border border-[#DCE3DE] text-sm" />
          </div>
          <button
            onClick={() => submitDecision('APPROVE')}
            className="w-full py-2.5 rounded-xl bg-[#0A835D] hover:bg-[#086B4C] text-white font-semibold text-sm flex items-center justify-center gap-2"
          >
            <CheckCircle2 className="w-4 h-4" /> Setujui & Terbitkan
          </button>
          <button
            onClick={() => submitDecision('REJECT')}
            className="w-full py-2.5 rounded-xl border border-red-300 text-red-600 hover:bg-red-50 font-semibold text-sm flex items-center justify-center gap-2"
          >
            <XCircle className="w-4 h-4" /> Minta Revisi / Tolak
          </button>
        </div>
      </div>
    </AdminShell>
  );
}
