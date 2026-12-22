'use client';

import { useEffect, useState } from 'react';
import AdminShell from '@/components/AdminShell';
import { apiFetch } from '@/lib/api';

export default function AdminSettingsPage() {
  const [settings, setSettings] = useState<Record<string, any>>({
    hemat_threshold_idr: 10000,
    monthly_reset_day: 25,
    review_sla_hours: 24,
    stale_price_days: 30,
  });
  const [logs, setLogs] = useState<any[]>([]);
  const [savedMsg, setSavedMsg] = useState('');

  const load = () => {
    apiFetch('/admin/settings').then((r) => {
      const map: Record<string, any> = {};
      (r.settings || []).forEach((s: any) => {
        map[s.key] = s.value_json;
      });
      setSettings((prev) => ({ ...prev, ...map }));
    });
    apiFetch('/admin/audit-logs').then((r) => setLogs(r.logs || []));
  };
  useEffect(() => { load(); }, []);

  const save = async (e: React.FormEvent) => {
    e.preventDefault();
    const res = await apiFetch('/admin/settings', { method: 'PUT', body: JSON.stringify(settings) });
    setSavedMsg(res.message);
    load();
  };

  return (
    <AdminShell title="Pengaturan Aplikasi & Audit Log (A10)" subtitle="Konfigurasi ambang hemat, reset bulanan, SLA tinjauan, serta rekam jejak tindakan admin.">
      <form onSubmit={save} className="bg-white rounded-2xl p-6 border border-[#E7EBE8] mb-6 space-y-4">
        <h2 className="font-bold">Parameter Operasional</h2>
        {savedMsg && <div className="text-xs bg-[#EAF8F3] text-[#0A835D] font-semibold px-3 py-2 rounded-xl">{savedMsg}</div>}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4">
          <Field label="Ambang Hemat (Rp)" value={settings.hemat_threshold_idr} onChange={(v) => setSettings({ ...settings, hemat_threshold_idr: Number(v) })} />
          <Field label="Hari Reset Bulanan" value={settings.monthly_reset_day} onChange={(v) => setSettings({ ...settings, monthly_reset_day: Number(v) })} />
          <Field label="SLA Tinjauan (jam)" value={settings.review_sla_hours} onChange={(v) => setSettings({ ...settings, review_sla_hours: Number(v) })} />
          <Field label="Harga Usang (hari)" value={settings.stale_price_days} onChange={(v) => setSettings({ ...settings, stale_price_days: Number(v) })} />
        </div>
        <button type="submit" className="px-5 py-2.5 rounded-xl bg-[#0A835D] text-white text-sm font-semibold">Simpan Pengaturan</button>
      </form>

      <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8]">
        <h2 className="font-bold mb-4">Audit Log Lengkap</h2>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs text-[#64746B] border-b border-[#ECEFED]">
                <th className="py-2 pr-4">Waktu</th>
                <th className="py-2 pr-4">Admin</th>
                <th className="py-2 pr-4">Aksi</th>
                <th className="py-2 pr-4">Entitas</th>
                <th className="py-2">Detail</th>
              </tr>
            </thead>
            <tbody>
              {logs.map((l) => (
                <tr key={l.id} className="border-b border-[#F3F5F4] last:border-0 text-xs">
                  <td className="py-2.5 pr-4 text-[#64746B] whitespace-nowrap">{new Date(l.created_at).toLocaleString('id-ID')}</td>
                  <td className="py-2.5 pr-4 font-semibold">{l.admin_name}</td>
                  <td className="py-2.5 pr-4"><span className="px-2 py-0.5 rounded-full bg-[#EAF8F3] text-[#0A835D] font-bold">{l.action}</span></td>
                  <td className="py-2.5 pr-4">{l.entity_type}</td>
                  <td className="py-2.5 text-[#64746B] max-w-xs truncate">{JSON.stringify(l.details)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </AdminShell>
  );
}

function Field({ label, value, onChange }: { label: string; value: any; onChange: (v: string) => void }) {
  return (
    <div>
      <label className="text-xs font-semibold text-[#4B5851]">{label}</label>
      <input
        type="number"
        value={value ?? ''}
        onChange={(e) => onChange(e.target.value)}
        className="mt-1 w-full px-3 py-2 rounded-xl border border-[#DCE3DE] text-sm"
      />
    </div>
  );
}
