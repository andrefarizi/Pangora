'use client';

import { useState } from 'react';
import AdminShell from '@/components/AdminShell';
import { DataState, Field, inputClass, Modal, Pill, plainButton, primaryButton, useFeedback } from '@/components/ui';
import { apiFetch, formatRp } from '@/lib/api';
import { useAdminData } from '@/lib/useAdminData';

export default function AdminWarungsPage() {
  const [tab, setTab] = useState<'warungs' | 'proposals'>('warungs');
  const [editing, setEditing] = useState<any>(null);
  const list = useAdminData('/admin/warungs');
  const queue = useAdminData('/admin/warung-proposals');
  const { confirm } = useFeedback();
  const warungs: any[] = list.data?.warungs || [];
  const proposals: any[] = queue.data?.proposals || [];
  const pending = proposals.filter((p) => p.status === 'PENDING').length;
  const staleDays = list.data?.stalePriceDays ?? 30;

  const markSurveyed = (w: any) =>
    confirm({
      title: 'Tandai sudah disurvei?',
      message: `Harga di ${w.name} dianggap masih benar per hari ini. Kalau harganya berubah, pilih Ubah.`,
      confirmText: 'Tandai disurvei',
      action: async () => {
        await apiFetch(`/admin/warungs/${w.id}`, { method: 'PATCH', body: JSON.stringify({ markSurveyed: true }) });
        await list.reload();
        return `${w.name} ditandai sudah disurvei.`;
      },
    });

  const review = (p: any, approve: boolean) =>
    confirm({
      title: approve ? 'Tambahkan warung ini?' : 'Tolak usulan?',
      message: approve ? `${p.warung_name} akan tampil di peta dan daftar warung aplikasi.` : 'Alasan ini dikirim ke pengusul.',
      confirmText: approve ? 'Tambahkan' : 'Tolak usulan',
      inputLabel: approve ? undefined : 'Alasan',
      danger: !approve,
      action: async (reviewNote) => {
        await apiFetch(`/admin/warung-proposals/${p.id}`, { method: 'PATCH', body: JSON.stringify({ status: approve ? 'APPROVED' : 'REJECTED', reviewNote }) });
        await Promise.all([queue.reload(), list.reload()]);
        return approve ? `${p.warung_name} ditambahkan.` : 'Usulan ditolak.';
      },
    });

  const tabClass = (active: boolean) =>
    `px-4 py-2 rounded-xl text-xs font-semibold border ${active ? 'bg-[#0A835D] border-[#0A835D] text-white' : 'bg-white border-[#DCE3DE]'}`;

  return (
    <AdminShell title="Warung" subtitle={`Data warung dan usulan pengguna. Harga perlu disurvei ulang setelah ${staleDays} hari.`}>
      <div className="flex flex-wrap gap-2 mb-5">
        <button onClick={() => setTab('warungs')} aria-pressed={tab === 'warungs'} className={tabClass(tab === 'warungs')}>Daftar warung ({warungs.length})</button>
        <button onClick={() => setTab('proposals')} aria-pressed={tab === 'proposals'} className={tabClass(tab === 'proposals')}>Usulan baru ({pending})</button>
      </div>

      {tab === 'warungs' ? (
        <DataState loading={list.loading} error={list.error} empty={warungs.length === 0} emptyText="Belum ada warung." onRetry={list.reload}>
          <div className="bg-white rounded-2xl border border-[#E7EBE8] overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-xs text-[#64746B] border-b border-[#ECEFED] bg-[#FAFBFA]">
                  <th className="py-3 px-4">Warung</th>
                  <th className="py-3 px-4">Area</th>
                  <th className="py-3 px-4">Termurah</th>
                  <th className="py-3 px-4">Menu</th>
                  <th className="py-3 px-4">Survei harga</th>
                  <th className="py-3 px-4">Aksi</th>
                </tr>
              </thead>
              <tbody>
                {warungs.map((w) => {
                  const age = Number(w.price_age_days || 0);
                  return (
                    <tr key={w.id} className="border-b border-[#F3F5F4] last:border-0">
                      <td className="py-3 px-4">
                        <div className="font-semibold">{w.name} {!w.is_open && <Pill text="Tutup sementara" tone="gray" />}</div>
                        <div className="text-xs text-[#64746B]">{w.address}</div>
                      </td>
                      <td className="py-3 px-4 text-xs">{w.area_tag}</td>
                      <td className="py-3 px-4 font-semibold">{formatRp(w.lowest_price_idr)}</td>
                      <td className="py-3 px-4">{w.menu_count}</td>
                      <td className="py-3 px-4">
                        <Pill text={age === 0 ? 'Hari ini' : `${age} hari lalu`} tone={age >= staleDays ? 'amber' : 'green'} />
                      </td>
                      <td className="py-3 px-4 whitespace-nowrap text-xs font-semibold text-[#0A835D]">
                        <button onClick={() => setEditing(w)} className="hover:underline mr-4">Ubah</button>
                        <button onClick={() => markSurveyed(w)} className="hover:underline">Tandai disurvei</button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </DataState>
      ) : (
        <DataState loading={queue.loading} error={queue.error} empty={proposals.length === 0} emptyText="Belum ada usulan warung." onRetry={queue.reload}>
          <div className="space-y-3">
            {proposals.map((p) => (
              <div key={p.id} className="bg-white rounded-2xl p-5 border border-[#E7EBE8] flex flex-wrap justify-between items-center gap-4">
                <div>
                  <div className="font-bold text-sm">{p.warung_name} <Pill code={p.status} /></div>
                  <div className="text-xs text-[#64746B] mt-1">{p.address} · {p.area_tag}</div>
                  <div className="text-xs mt-1">{p.menu_sample} · {formatRp(p.suggested_price_idr)}</div>
                  <div className="text-xs text-[#64746B] mt-1">Diusulkan {p.submitter_name || 'pengguna'}{p.review_note && ` · Catatan: ${p.review_note}`}</div>
                </div>
                {p.status === 'PENDING' && (
                  <div className="flex gap-2">
                    <button onClick={() => review(p, true)} className={primaryButton}>Tambahkan</button>
                    <button onClick={() => review(p, false)} className={plainButton}>Tolak</button>
                  </div>
                )}
              </div>
            ))}
          </div>
        </DataState>
      )}
      {editing && <EditWarung warung={editing} onClose={() => setEditing(null)} onSaved={list.reload} />}
    </AdminShell>
  );
}

function EditWarung({ warung, onClose, onSaved }: { warung: any; onClose: () => void; onSaved: () => Promise<void> }) {
  const { notify } = useFeedback();
  const [form, setForm] = useState({ name: warung.name, address: warung.address, price: String(warung.lowest_price_idr), isOpen: warung.is_open });
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const save = async (e: React.FormEvent) => {
    e.preventDefault();
    if (busy) return;
    setBusy(true);
    const price = Number(form.price);
    try {
      await apiFetch(`/admin/warungs/${warung.id}`, {
        method: 'PATCH',
        // Harga yang baru diubah berarti baru disurvei.
        body: JSON.stringify({ name: form.name, address: form.address, lowestPriceIdr: price, isOpen: form.isOpen, markSurveyed: price !== Number(warung.lowest_price_idr) }),
      });
      await onSaved();
      onClose();
      notify(`${form.name} disimpan.`);
    } catch (err: any) {
      setError(err.message);
      setBusy(false);
    }
  };

  return (
    <Modal title="Ubah warung" onClose={onClose}>
      <form onSubmit={save} className="space-y-4">
        <Field label="Nama"><input required value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} className={inputClass} /></Field>
        <Field label="Alamat"><input required value={form.address} onChange={(e) => setForm({ ...form, address: e.target.value })} className={inputClass} /></Field>
        <Field label="Harga termurah (Rp)"><input required type="number" min={500} value={form.price} onChange={(e) => setForm({ ...form, price: e.target.value })} className={inputClass} /></Field>
        <label className="flex items-center gap-2 text-sm">
          <input type="checkbox" checked={!form.isOpen} onChange={(e) => setForm({ ...form, isOpen: !e.target.checked })} />
          Tutup sementara
        </label>
        {error && <p role="alert" className="text-xs text-red-700 bg-red-50 border border-red-200 rounded-xl px-3 py-2">{error}</p>}
        <div className="flex justify-end gap-2">
          <button type="button" onClick={onClose} className={plainButton}>Batal</button>
          <button type="submit" disabled={busy} className={primaryButton}>{busy ? 'Menyimpan...' : 'Simpan'}</button>
        </div>
      </form>
    </Modal>
  );
}
