'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { Users, ChefHat, ShieldAlert, Store, Clock, AlertTriangle, CheckCircle2 } from 'lucide-react';
import AdminShell from '@/components/AdminShell';
import { apiFetch } from '@/lib/api';

export default function AdminOverviewPage() {
  const [data, setData] = useState<any>(null);
  const [error, setError] = useState('');

  useEffect(() => {
    apiFetch('/admin/overview')
      .then(setData)
      .catch((err) => setError(err.message));
  }, []);

  const k = data?.kpis;
  const maxExpenses = Math.max(1, ...(data?.weeklyActivity || []).map((x: any) => x.expenses));

  return (
    <AdminShell
      title="Ringkasan Platform (A1)"
      subtitle="Pantau KPI operasional, antrean moderasi resep, dan peringatan survei harga warung."
    >
      {error && (
        <div className="mb-6 bg-red-50 border border-red-200 text-red-700 px-4 py-3 rounded-xl text-sm">
          {error}
        </div>
      )}

      {/* KPI Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
        <KpiCard icon={Users} label="Total Pengguna" value={k?.totalUsers ?? '—'} tone="emerald" />
        <KpiCard icon={ChefHat} label="Resep Menunggu Tinjau" value={k?.pendingRecipes ?? '—'} tone="amber" href="/recipes" />
        <KpiCard icon={ShieldAlert} label="Laporan Komunitas" value={k?.pendingReports ?? '—'} tone="rose" href="/reports" />
        <KpiCard icon={Store} label="Warung Harga Usang (>30h)" value={k?.stalePriceWarungs ?? '—'} tone="blue" href="/warungs" />
      </div>

      {/* Secondary Stats + SLA Alerts */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-6">
        <div className="lg:col-span-2 bg-white rounded-2xl p-6 border border-[#E7EBE8]">
          <h2 className="font-bold text-base mb-1">Aktivitas 7 Hari Terakhir</h2>
          <p className="text-xs text-[#64746B] mb-6">Catatan pengeluaran harian & pengajuan resep baru</p>
          <div className="flex items-end gap-4 h-44 px-2">
            {(data?.weeklyActivity || []).map((item: any) => (
              <div key={item.day} className="flex-1 flex flex-col items-center gap-2">
                <div className="w-full flex items-end justify-center gap-1.5 h-32">
                  <div
                    className="w-4 rounded-t-md bg-[#0A835D]"
                    style={{ height: `${Math.max(12, (item.expenses / maxExpenses) * 100)}%` }}
                    title={`Pengeluaran: ${item.expenses}`}
                  />
                  <div
                    className="w-4 rounded-t-md bg-[#F5B700]"
                    style={{ height: `${Math.max(12, (item.recipes / 10) * 100)}%` }}
                    title={`Resep: ${item.recipes}`}
                  />
                </div>
                <span className="text-xs font-medium text-[#64746B]">{item.day}</span>
              </div>
            ))}
          </div>
          <div className="flex items-center gap-4 mt-4 text-xs text-[#64746B]">
            <span className="flex items-center gap-1.5"><span className="w-3 h-3 rounded bg-[#0A835D] inline-block" /> Catatan Budget</span>
            <span className="flex items-center gap-1.5"><span className="w-3 h-3 rounded bg-[#F5B700] inline-block" /> Resep Baru</span>
          </div>
        </div>

        <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8] space-y-4">
          <h2 className="font-bold text-base">Antrean Prioritas & SLA</h2>
          <AlertRow icon={Clock} label="Resep Perlu Tinjau (<24 jam)" count={k?.pendingRecipes ?? 0} href="/recipes" />
          <AlertRow icon={AlertTriangle} label="Usulan Warung Baru" count={k?.pendingWarungProposals ?? 0} href="/warungs" />
          <AlertRow icon={ShieldAlert} label="Tiket Bantuan Terbuka" count={k?.openTickets ?? 0} href="/support" />
          <AlertRow icon={CheckCircle2} label="Resep Terbit & Aktif" count={k?.publishedRecipes ?? 0} href="/recipes" />
          <AlertRow icon={Store} label="Bahan TKPI Terdaftar" count={k?.totalIngredients ?? 0} href="/ingredients" />
        </div>
      </div>

      {/* Recent Audit Logs */}
      <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8]">
        <div className="flex items-center justify-between mb-4">
          <h2 className="font-bold text-base">Log Aktivitas Admin Terbaru</h2>
          <Link href="/settings" className="text-xs font-semibold text-[#0A835D] hover:underline">Lihat semua →</Link>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs text-[#64746B] border-b border-[#ECEFED]">
                <th className="py-2 pr-4">Admin</th>
                <th className="py-2 pr-4">Aksi</th>
                <th className="py-2 pr-4">Entitas</th>
                <th className="py-2">Waktu</th>
              </tr>
            </thead>
            <tbody>
              {(data?.recentAudit || []).map((log: any) => (
                <tr key={log.id} className="border-b border-[#F3F5F4] last:border-0">
                  <td className="py-2.5 pr-4 font-medium">{log.admin_name}</td>
                  <td className="py-2.5 pr-4">
                    <span className="px-2 py-0.5 rounded-full text-xs font-semibold bg-[#EAF8F3] text-[#0A835D]">
                      {log.action}
                    </span>
                  </td>
                  <td className="py-2.5 pr-4 text-[#64746B]">{log.entity_type}</td>
                  <td className="py-2.5 text-xs text-[#64746B]">{new Date(log.created_at).toLocaleString('id-ID')}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </AdminShell>
  );
}

function KpiCard({ icon: Icon, label, value, tone, href }: any) {
  const tones: Record<string, string> = {
    emerald: 'bg-[#EAF8F3] text-[#0A835D]',
    amber: 'bg-amber-50 text-amber-700',
    rose: 'bg-rose-50 text-rose-700',
    blue: 'bg-sky-50 text-sky-700',
  };
  const inner = (
    <div className="bg-white rounded-2xl p-5 border border-[#E7EBE8] hover:border-[#0A835D]/40 transition">
      <div className={`w-10 h-10 rounded-xl flex items-center justify-center mb-3 ${tones[tone]}`}>
        <Icon className="w-5 h-5" />
      </div>
      <div className="text-2xl font-extrabold text-[#141B17]">{value}</div>
      <div className="text-xs text-[#64746B] mt-0.5">{label}</div>
    </div>
  );
  return href ? <Link href={href}>{inner}</Link> : inner;
}

function AlertRow({ icon: Icon, label, count, href }: any) {
  return (
    <Link href={href} className="flex items-center justify-between p-3 rounded-xl bg-[#F8F9F8] hover:bg-[#EAF8F3] transition">
      <span className="flex items-center gap-2.5 text-xs font-medium text-[#3A4640]">
        <Icon className="w-4 h-4 text-[#0A835D]" />
        {label}
      </span>
      <span className="text-xs font-bold px-2 py-0.5 rounded-full bg-white border border-[#DCE3DE]">{count}</span>
    </Link>
  );
}
