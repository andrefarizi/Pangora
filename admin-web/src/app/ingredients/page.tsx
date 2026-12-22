'use client';

import { useEffect, useState } from 'react';
import { Plus, Trash2 } from 'lucide-react';
import AdminShell from '@/components/AdminShell';
import { apiFetch, formatRp } from '@/lib/api';

export default function AdminIngredientsPage() {
  const [items, setItems] = useState<any[]>([]);
  const [name, setName] = useState('');
  const [category, setCategory] = useState('SAYUR');
  const [price, setPrice] = useState('3500');
  const [cal, setCal] = useState('45');
  const [pro, setPro] = useState('2.5');

  const load = () => apiFetch('/admin/ingredients').then((r) => setItems(r.ingredients || []));
  useEffect(() => { load(); }, []);

  const addIngredient = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!name.trim()) return;
    await apiFetch('/admin/ingredients', {
      method: 'POST',
      body: JSON.stringify({
        name: name.trim(),
        category,
        defaultUnit: '100g',
        avgPriceIdr: Number(price),
        caloriesPer100g: Number(cal),
        proteinPer100g: Number(pro),
      }),
    });
    setName('');
    load();
  };

  const remove = async (id: string) => {
    await apiFetch(`/admin/ingredients/${id}`, { method: 'DELETE' });
    load();
  };

  return (
    <AdminShell title="Master Bahan & Gizi TKPI (A7)" subtitle="Basis data acuan harga pasar dan nilai gizi per 100g untuk Scan Bahan AI & Kalkulator Resep.">
      <form onSubmit={addIngredient} className="bg-white rounded-2xl p-5 border border-[#E7EBE8] mb-6 grid grid-cols-1 md:grid-cols-6 gap-3 items-end">
        <div className="md:col-span-2">
          <label className="text-xs font-semibold text-[#4B5851]">Nama Bahan</label>
          <input value={name} onChange={(e) => setName(e.target.value)} placeholder="Mis. Brokoli segar" className="mt-1 w-full px-3 py-2 rounded-xl border border-[#DCE3DE] text-sm" />
        </div>
        <div>
          <label className="text-xs font-semibold text-[#4B5851]">Kategori</label>
          <select value={category} onChange={(e) => setCategory(e.target.value)} className="mt-1 w-full px-3 py-2 rounded-xl border border-[#DCE3DE] text-sm bg-white">
            <option value="SAYUR">SAYUR</option>
            <option value="LAUK">LAUK</option>
            <option value="POKOK">POKOK</option>
            <option value="BUMBU">BUMBU</option>
            <option value="BUAH">BUAH</option>
          </select>
        </div>
        <div>
          <label className="text-xs font-semibold text-[#4B5851]">Harga (Rp)</label>
          <input type="number" value={price} onChange={(e) => setPrice(e.target.value)} className="mt-1 w-full px-3 py-2 rounded-xl border border-[#DCE3DE] text-sm" />
        </div>
        <div>
          <label className="text-xs font-semibold text-[#4B5851]">Kal / Protein</label>
          <div className="flex gap-1 mt-1">
            <input type="number" value={cal} onChange={(e) => setCal(e.target.value)} className="w-1/2 px-2 py-2 rounded-xl border border-[#DCE3DE] text-sm" title="kkal/100g" />
            <input type="number" step="0.1" value={pro} onChange={(e) => setPro(e.target.value)} className="w-1/2 px-2 py-2 rounded-xl border border-[#DCE3DE] text-sm" title="protein g/100g" />
          </div>
        </div>
        <button type="submit" className="bg-[#0A835D] text-white font-semibold py-2.5 px-4 rounded-xl text-sm flex items-center justify-center gap-1.5">
          <Plus className="w-4 h-4" /> Tambah
        </button>
      </form>

      <div className="bg-white rounded-2xl border border-[#E7EBE8] overflow-x-auto">
        <table className="w-full text-sm">
          <thead>
            <tr className="text-left text-xs text-[#64746B] border-b border-[#ECEFED] bg-[#FAFBFA]">
              <th className="py-3 px-4">Kode TKPI</th>
              <th className="py-3 px-4">Nama Bahan</th>
              <th className="py-3 px-4">Kategori</th>
              <th className="py-3 px-4">Harga Rata-rata</th>
              <th className="py-3 px-4">Kalori / 100g</th>
              <th className="py-3 px-4">Protein / 100g</th>
              <th className="py-3 px-4">Aksi</th>
            </tr>
          </thead>
          <tbody>
            {items.map((i) => (
              <tr key={i.id} className="border-b border-[#F3F5F4] last:border-0">
                <td className="py-2.5 px-4 text-xs text-[#64746B]">{i.tkpi_code || '—'}</td>
                <td className="py-2.5 px-4 font-semibold">{i.name}</td>
                <td className="py-2.5 px-4"><span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-[#EAF8F3] text-[#0A835D]">{i.category}</span></td>
                <td className="py-2.5 px-4">{formatRp(i.avg_price_idr)} / {i.default_unit}</td>
                <td className="py-2.5 px-4">{i.calories_per_100g} kkal</td>
                <td className="py-2.5 px-4">{i.protein_per_100g} g</td>
                <td className="py-2.5 px-4">
                  <button onClick={() => remove(i.id)} className="text-red-500 hover:text-red-700">
                    <Trash2 className="w-4 h-4" />
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </AdminShell>
  );
}
