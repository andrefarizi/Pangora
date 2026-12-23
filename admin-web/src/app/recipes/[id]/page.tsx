'use client';

import Link from 'next/link';
import { useParams, useRouter } from 'next/navigation';
import { useEffect, useState } from 'react';
import { ArrowLeft, CheckCircle2, ImageOff, XCircle } from 'lucide-react';
import AdminShell from '@/components/AdminShell';
import { DataState, Field, inputClass, primaryButton, useFeedback } from '@/components/ui';
import { apiFetch, formatRp, photoUrl } from '@/lib/api';
import { label } from '@/lib/labels';
import { useAdminData } from '@/lib/useAdminData';

export default function AdminRecipeReviewPage() {
  const id = String(useParams().id);
  const router = useRouter();
  const { confirm, notify } = useFeedback();
  const { data, error, loading, reload } = useAdminData(`/admin/recipes/${id}`);
  const [form, setForm] = useState({ cost: '', calories: '', protein: '' });
  const r = data?.recipe;

  useEffect(() => {
    if (r) setForm({ cost: String(r.estimated_cost_per_serving), calories: String(r.calories_per_serving), protein: String(r.protein_per_serving) });
  }, [r]);

  const send = async (body: object) => {
    const res = await apiFetch(`/admin/recipes/${id}/review`, { method: 'PATCH', body: JSON.stringify(body) });
    router.push('/recipes');
    return res.message as string;
  };

  const approve = () => {
    const values = Object.values(form);
    if (values.some((v) => v.trim() === '' || !(Number(v) >= 0)) || !Number.isInteger(Number(form.cost)) || !Number.isInteger(Number(form.calories))) {
      notify('Isi biaya, kalori, dan protein dengan angka yang benar.', true);
      return;
    }
    confirm({
      title: 'Terbitkan resep?',
      message: `"${r.title}" akan tampil di Komunitas dengan biaya ${formatRp(form.cost)}, ${form.calories} kkal, dan ${form.protein} g protein per porsi.`,
      confirmText: 'Terbitkan',
      action: () =>
        send({
          decision: 'APPROVE',
          estimatedCostPerServing: Number(form.cost),
          caloriesPerServing: Number(form.calories),
          proteinPerServing: Number(form.protein),
        }),
    });
  };

  const reject = () =>
    confirm({
      title: r.status === 'PUBLISHED' ? 'Tarik resep dari Komunitas?' : 'Tolak resep?',
      message: 'Alasan ini dikirim ke kreator supaya resepnya bisa diperbaiki.',
      confirmText: r.status === 'PUBLISHED' ? 'Tarik resep' : 'Tolak resep',
      inputLabel: 'Alasan',
      danger: true,
      action: (rejectionReason) => send({ decision: 'REJECT', rejectionReason }),
    });

  const photo = photoUrl(r?.cover_photo_url);

  return (
    <AdminShell title={r?.title || 'Detail Resep'} subtitle={r && `Oleh ${r.author_name} (${r.author_email}) · ${label(r.status)}`}>
      <Link href="/recipes" className="inline-flex items-center gap-1.5 text-xs font-semibold text-[#0A835D] mb-4">
        <ArrowLeft className="w-4 h-4" /> Kembali ke daftar
      </Link>

      <DataState loading={loading} error={error} empty={!data} emptyText="Resep tidak ditemukan." onRetry={reload}>
        {data && (
          <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
            <div className="lg:col-span-2 space-y-5">
              <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8]">
                {photo ? (
                  // eslint-disable-next-line @next/next/no-img-element
                  <img src={photo} alt={`Foto ${r.title}`} className="w-full h-64 object-cover rounded-xl mb-4" />
                ) : (
                  <div className="w-full h-32 rounded-xl mb-4 bg-[#F3F5F4] text-[#64746B] text-sm flex items-center justify-center gap-2">
                    <ImageOff className="w-4 h-4" /> Kreator belum mengunggah foto
                  </div>
                )}
                {r.short_story && <p className="text-sm text-[#4B5851] mb-4">{r.short_story}</p>}
                <div className="flex flex-wrap gap-2 text-xs">
                  {[`Kategori: ${r.category}`, `Waktu: ${r.cook_time_minutes} menit`, `Porsi: ${r.servings}`, `Alat: ${label(r.cook_tool)}`].map((t) => (
                    <span key={t} className="px-3 py-1.5 rounded-lg bg-[#F3F5F4] font-semibold">{t}</span>
                  ))}
                </div>
                {r.rejection_reason && <p className="mt-4 text-sm text-red-700 bg-red-50 rounded-xl px-3 py-2">Alasan penolakan: {r.rejection_reason}</p>}
              </div>

              <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8]">
                <h2 className="font-bold mb-3">Bahan ({data.ingredients.length})</h2>
                {data.ingredients.length === 0 && <p className="text-sm text-[#64746B]">Kreator belum menulis bahan.</p>}
                <ul className="text-sm">
                  {data.ingredients.map((i: any) => (
                    <li key={i.id} className="flex justify-between gap-4 py-2 border-b border-[#F3F5F4] last:border-0">
                      <span>{i.name} <span className="text-[#64746B]">{i.amount_label}</span></span>
                      <span className="font-semibold">{formatRp(i.estimated_price_idr)}</span>
                    </li>
                  ))}
                </ul>
              </div>

              <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8]">
                <h2 className="font-bold mb-3">Langkah memasak ({data.steps.length})</h2>
                {data.steps.length === 0 && <p className="text-sm text-[#64746B]">Kreator belum menulis langkah.</p>}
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

            <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8] h-fit space-y-4">
              {r.status === 'IN_REVIEW' && (
                <>
                  <h2 className="font-bold">Koreksi per porsi</h2>
                  <Field label="Biaya (Rp)">
                    <input type="number" min={0} value={form.cost} onChange={(e) => setForm({ ...form, cost: e.target.value })} className={inputClass} />
                  </Field>
                  <Field label="Kalori (kkal)">
                    <input type="number" min={0} value={form.calories} onChange={(e) => setForm({ ...form, calories: e.target.value })} className={inputClass} />
                  </Field>
                  <Field label="Protein (g)">
                    <input type="number" min={0} step="0.1" value={form.protein} onChange={(e) => setForm({ ...form, protein: e.target.value })} className={inputClass} />
                  </Field>
                  <button onClick={approve} className={`${primaryButton} w-full flex items-center justify-center gap-2`}>
                    <CheckCircle2 className="w-4 h-4" /> Terbitkan
                  </button>
                </>
              )}
              {(r.status === 'IN_REVIEW' || r.status === 'PUBLISHED') && (
                <button onClick={reject} className="w-full px-4 py-2 rounded-xl border border-red-300 text-red-600 hover:bg-red-50 font-semibold text-sm flex items-center justify-center gap-2">
                  <XCircle className="w-4 h-4" /> {r.status === 'PUBLISHED' ? 'Tarik dari Komunitas' : 'Tolak'}
                </button>
              )}
              {r.status === 'DRAFT' && <p className="text-sm text-[#64746B]">Resep ini masih draf. Tinjauan bisa dilakukan setelah kreator mengirimnya.</p>}
              {r.status === 'REJECTED' && <p className="text-sm text-[#64746B]">Resep ini sudah ditolak. Tunggu kreator mengirim perbaikannya.</p>}
            </div>
          </div>
        )}
      </DataState>
    </AdminShell>
  );
}
