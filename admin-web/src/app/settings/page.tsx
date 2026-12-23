'use client';

import { useEffect, useState } from 'react';
import AdminShell from '@/components/AdminShell';
import { DataState, Field, inputClass, Pill, primaryButton, useFeedback } from '@/components/ui';
import { apiFetch, formatRp, formatTime } from '@/lib/api';
import { describeDetails, label } from '@/lib/labels';
import { useAdminData, useDebounced } from '@/lib/useAdminData';

const FIELDS = [
  { key: 'hemat_threshold_idr', label: 'Ambang hemat (Rp)', min: 1000, max: 100000, hint: 'Menu dengan harga sampai angka ini mendapat label Hemat.' },
  { key: 'review_sla_hours', label: 'Batas waktu tinjauan (jam)', min: 1, max: 168, hint: 'Resep yang menunggu lebih lama ditandai di Ringkasan.' },
  { key: 'stale_price_days', label: 'Batas usia harga (hari)', min: 1, max: 365, hint: 'Setelah lewat, harga warung perlu disurvei ulang.' },
] as const;

export default function AdminSettingsPage() {
  const settings = useAdminData('/admin/settings');
  const [q, setQ] = useState('');
  const search = useDebounced(q.trim());
  const audit = useAdminData(`/admin/audit-logs${search ? `?q=${encodeURIComponent(search)}` : ''}`);
  const { confirm } = useFeedback();
  const [form, setForm] = useState<Record<string, string>>({});
  const saved = settings.data?.settings;
  const logs: any[] = audit.data?.logs || [];

  useEffect(() => {
    if (saved) setForm(Object.fromEntries(FIELDS.map((f) => [f.key, String(saved[f.key])])));
  }, [saved]);

  const changed = FIELDS.filter((f) => saved && form[f.key] !== undefined && form[f.key] !== String(saved[f.key]));

  const save = (e: React.FormEvent) => {
    e.preventDefault();
    confirm({
      title: 'Simpan pengaturan?',
      message: changed.map((f) => `${f.label}: ${saved[f.key]} menjadi ${form[f.key]}`).join('. ') + '.' + (changed.some((f) => f.key === 'hemat_threshold_idr') ? ` Label Hemat semua menu dihitung ulang dengan batas ${formatRp(form.hemat_threshold_idr)}.` : ''),
      confirmText: 'Simpan',
      action: async () => {
        await apiFetch('/admin/settings', { method: 'PUT', body: JSON.stringify(Object.fromEntries(changed.map((f) => [f.key, Number(form[f.key])]))) });
        await Promise.all([settings.reload(), audit.reload()]);
        return 'Pengaturan disimpan.';
      },
    });
  };

  return (
    <AdminShell title="Pengaturan & Log" subtitle="Aturan aplikasi dan riwayat tindakan admin.">
      <DataState loading={settings.loading} error={settings.error} empty={!saved} emptyText="Pengaturan tidak ditemukan." onRetry={settings.reload}>
        <form onSubmit={save} className="bg-white rounded-2xl p-6 border border-[#E7EBE8] mb-6 space-y-4">
          <h2 className="font-bold">Aturan aplikasi</h2>
          <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
            {FIELDS.map((f) => (
              <Field key={f.key} label={f.label} hint={f.hint}>
                <input required type="number" min={f.min} max={f.max} value={form[f.key] ?? ''} onChange={(e) => setForm({ ...form, [f.key]: e.target.value })} className={inputClass} />
              </Field>
            ))}
          </div>
          <button type="submit" disabled={changed.length === 0} className={primaryButton}>Simpan</button>
        </form>
      </DataState>

      <div className="flex flex-wrap items-center justify-between gap-3 mb-3 mt-6">
        <h2 className="font-bold">Riwayat tindakan admin</h2>
        <div className="w-full sm:w-64">
          <input value={q} onChange={(e) => setQ(e.target.value)} aria-label="Cari riwayat" placeholder="Cari nama admin..." className={inputClass} />
        </div>
      </div>
      <DataState loading={audit.loading} error={audit.error} empty={logs.length === 0} emptyText="Tidak ada riwayat yang cocok." onRetry={audit.reload}>
        <div className="bg-white rounded-2xl border border-[#E7EBE8] overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs text-[#64746B] border-b border-[#ECEFED] bg-[#FAFBFA]">
                <th className="py-3 px-4">Waktu</th>
                <th className="py-3 px-4">Admin</th>
                <th className="py-3 px-4">Tindakan</th>
                <th className="py-3 px-4">Detail</th>
              </tr>
            </thead>
            <tbody>
              {logs.map((l) => (
                <tr key={l.id} className="border-b border-[#F3F5F4] last:border-0 text-xs">
                  <td className="py-2.5 px-4 text-[#64746B] whitespace-nowrap">{formatTime(l.created_at)}</td>
                  <td className="py-2.5 px-4 font-semibold">{l.admin_name}</td>
                  <td className="py-2.5 px-4"><Pill text={label(l.action)} /></td>
                  <td className="py-2.5 px-4 text-[#64746B] break-words">{describeDetails(l.details)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </DataState>
    </AdminShell>
  );
}
