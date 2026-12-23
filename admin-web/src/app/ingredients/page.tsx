'use client';

import { useState } from 'react';
import { Pencil, Plus, Trash2 } from 'lucide-react';
import AdminShell from '@/components/AdminShell';
import { DataState, Field, inputClass, Modal, Pill, plainButton, primaryButton, useFeedback } from '@/components/ui';
import { apiFetch, formatRp } from '@/lib/api';
import { label } from '@/lib/labels';
import { useAdminData } from '@/lib/useAdminData';

const CATEGORIES = ['SAYUR', 'LAUK', 'POKOK', 'BUMBU', 'BUAH'];

export default function AdminIngredientsPage() {
  const { data, error, loading, reload } = useAdminData('/admin/ingredients');
  const { confirm } = useFeedback();
  const [q, setQ] = useState('');
  const [category, setCategory] = useState('');
  const [form, setForm] = useState<{ item: any } | null>(null);
  const items: any[] = data?.ingredients || [];
  const term = q.trim().toLowerCase();
  const shown = items.filter((i) => (!category || i.category === category) && (!term || `${i.name} ${i.tkpi_code || ''}`.toLowerCase().includes(term)));

  const remove = (item: any) =>
    confirm({
      title: 'Hapus bahan?',
      message: `${item.name} dihapus permanen dan tidak dikenali lagi saat scan bahan.`,
      confirmText: 'Hapus',
      danger: true,
      action: async () => {
        await apiFetch(`/admin/ingredients/${item.id}`, { method: 'DELETE' });
        await reload();
        return `${item.name} dihapus.`;
      },
    });

  return (
    <AdminShell title="Bahan & Gizi" subtitle="Acuan harga pasar dan gizi per 100 g untuk scan bahan dan perhitungan resep.">
      <div className="flex flex-wrap items-center gap-3 mb-5">
        <div className="w-full sm:w-64">
          <input value={q} onChange={(e) => setQ(e.target.value)} aria-label="Cari bahan" placeholder="Cari nama atau kode TKPI..." className={inputClass} />
        </div>
        <div className="w-44">
          <select value={category} onChange={(e) => setCategory(e.target.value)} aria-label="Saring kategori" className={inputClass}>
            <option value="">Semua kategori</option>
            {CATEGORIES.map((c) => <option key={c} value={c}>{label(c)}</option>)}
          </select>
        </div>
        <button onClick={() => setForm({ item: null })} className={`${primaryButton} sm:ml-auto flex items-center gap-1.5`}>
          <Plus className="w-4 h-4" /> Tambah bahan
        </button>
      </div>

      <DataState loading={loading} error={error} empty={shown.length === 0} emptyText={items.length ? 'Tidak ada bahan yang cocok.' : 'Belum ada bahan.'} onRetry={reload}>
        <div className="bg-white rounded-2xl border border-[#E7EBE8] overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs text-[#64746B] border-b border-[#ECEFED] bg-[#FAFBFA]">
                <th className="py-3 px-4">Bahan</th>
                <th className="py-3 px-4">Kategori</th>
                <th className="py-3 px-4">Harga</th>
                <th className="py-3 px-4">Kalori</th>
                <th className="py-3 px-4">Protein</th>
                <th className="py-3 px-4">Karbo</th>
                <th className="py-3 px-4">Lemak</th>
                <th className="py-3 px-4">Aksi</th>
              </tr>
            </thead>
            <tbody>
              {shown.map((i) => (
                <tr key={i.id} className="border-b border-[#F3F5F4] last:border-0">
                  <td className="py-2.5 px-4"><div className="font-semibold">{i.name}</div><div className="text-xs text-[#64746B]">{i.tkpi_code || 'Tanpa kode TKPI'}</div></td>
                  <td className="py-2.5 px-4"><Pill text={label(i.category)} /></td>
                  <td className="py-2.5 px-4 whitespace-nowrap">{formatRp(i.avg_price_idr)} / {i.default_unit}</td>
                  <td className="py-2.5 px-4 whitespace-nowrap">{i.calories_per_100g} kkal</td>
                  <td className="py-2.5 px-4 whitespace-nowrap">{i.protein_per_100g} g</td>
                  <td className="py-2.5 px-4 whitespace-nowrap">{i.carbs_per_100g} g</td>
                  <td className="py-2.5 px-4 whitespace-nowrap">{i.fat_per_100g} g</td>
                  <td className="py-2.5 px-4 whitespace-nowrap">
                    <button onClick={() => setForm({ item: i })} aria-label={`Ubah ${i.name}`} className="p-1.5 text-[#0A835D] hover:bg-[#EAF8F3] rounded-lg"><Pencil className="w-4 h-4" /></button>
                    <button onClick={() => remove(i)} aria-label={`Hapus ${i.name}`} className="p-1.5 text-red-600 hover:bg-red-50 rounded-lg"><Trash2 className="w-4 h-4" /></button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </DataState>
      {form && <IngredientForm item={form.item} onClose={() => setForm(null)} onSaved={reload} />}
    </AdminShell>
  );
}

function IngredientForm({ item, onClose, onSaved }: { item: any; onClose: () => void; onSaved: () => Promise<void> }) {
  const { notify } = useFeedback();
  const [v, setV] = useState({
    name: item?.name ?? '',
    category: item?.category ?? 'SAYUR',
    unit: item?.default_unit ?? '100g',
    price: String(item?.avg_price_idr ?? ''),
    calories: String(item?.calories_per_100g ?? ''),
    protein: String(item?.protein_per_100g ?? ''),
    carbs: String(item?.carbs_per_100g ?? ''),
    fat: String(item?.fat_per_100g ?? ''),
  });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const set = (key: keyof typeof v) => (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => setV({ ...v, [key]: e.target.value });

  const save = async (e: React.FormEvent) => {
    e.preventDefault();
    if (busy) return;
    setBusy(true);
    try {
      await apiFetch(item ? `/admin/ingredients/${item.id}` : '/admin/ingredients', {
        method: item ? 'PATCH' : 'POST',
        body: JSON.stringify({
          name: v.name,
          category: v.category,
          defaultUnit: v.unit,
          avgPriceIdr: Number(v.price),
          caloriesPer100g: Number(v.calories),
          proteinPer100g: Number(v.protein),
          carbsPer100g: Number(v.carbs),
          fatPer100g: Number(v.fat),
        }),
      });
      await onSaved();
      onClose();
      notify(`${v.name.trim()} disimpan.`);
    } catch (err: any) {
      setError(err.message);
      setBusy(false);
    }
  };

  return (
    <Modal title={item ? 'Ubah bahan' : 'Tambah bahan'} onClose={onClose}>
      <form onSubmit={save} className="space-y-4">
        <Field label="Nama bahan"><input required value={v.name} onChange={set('name')} placeholder="Mis. Brokoli segar" className={inputClass} /></Field>
        <div className="grid grid-cols-2 gap-3">
          <Field label="Kategori">
            <select value={v.category} onChange={set('category')} className={inputClass}>{CATEGORIES.map((c) => <option key={c} value={c}>{label(c)}</option>)}</select>
          </Field>
          <Field label="Satuan harga"><input required value={v.unit} onChange={set('unit')} placeholder="100g, ikat, butir" className={inputClass} /></Field>
        </div>
        <Field label="Harga per satuan (Rp)"><input required type="number" min={100} value={v.price} onChange={set('price')} className={inputClass} /></Field>
        <p className="text-xs font-semibold text-[#4B5851]">Gizi per 100 g</p>
        <div className="grid grid-cols-2 gap-3">
          <Field label="Kalori (kkal)"><input required type="number" min={0} max={900} value={v.calories} onChange={set('calories')} className={inputClass} /></Field>
          <Field label="Protein (g)"><input required type="number" min={0} max={100} step="any" value={v.protein} onChange={set('protein')} className={inputClass} /></Field>
          <Field label="Karbohidrat (g)"><input required type="number" min={0} max={100} step="any" value={v.carbs} onChange={set('carbs')} className={inputClass} /></Field>
          <Field label="Lemak (g)"><input required type="number" min={0} max={100} step="any" value={v.fat} onChange={set('fat')} className={inputClass} /></Field>
        </div>
        {error && <p role="alert" className="text-xs text-red-700 bg-red-50 border border-red-200 rounded-xl px-3 py-2">{error}</p>}
        <div className="flex justify-end gap-2">
          <button type="button" onClick={onClose} className={plainButton}>Batal</button>
          <button type="submit" disabled={busy} className={primaryButton}>{busy ? 'Menyimpan...' : 'Simpan'}</button>
        </div>
      </form>
    </Modal>
  );
}
