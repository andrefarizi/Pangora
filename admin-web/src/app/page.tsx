'use client';

import Link from 'next/link';
import { AlertTriangle, ChefHat, Clock, Headset, ShieldAlert, Store, Users } from 'lucide-react';
import AdminShell from '@/components/AdminShell';
import { DataState, Pill } from '@/components/ui';
import { canOpen } from '@/lib/access';
import { formatTime, getAdminUser } from '@/lib/api';
import { label } from '@/lib/labels';
import { useAdminData } from '@/lib/useAdminData';

type Day = { date: string; recipes: number; expenses: number };

export default function AdminOverviewPage() {
  const { data, error, loading, reload } = useAdminData('/admin/overview');
  const k = data?.kpis;
  const role = getAdminUser()?.role;

  return (
    <AdminShell title="Ringkasan" subtitle="Hal yang perlu ditangani dan aktivitas aplikasi minggu ini.">
      <DataState loading={loading} error={error} empty={!data} emptyText="Belum ada data." onRetry={reload}>
        {data && (
          <>
            <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
              <KpiCard icon={Users} label="Pengguna aplikasi" value={k.totalUsers} tone="emerald" href="/users" role={role} />
              <KpiCard icon={ChefHat} label="Resep menunggu tinjauan" value={k.pendingRecipes} tone="amber" href="/recipes" role={role} />
              <KpiCard icon={ShieldAlert} label="Laporan komunitas" value={k.pendingReports} tone="rose" href="/reports" role={role} />
              <KpiCard icon={Store} label={`Warung dengan harga lebih dari ${data.limits.stalePriceDays} hari`} value={k.stalePriceWarungs} tone="blue" href="/warungs" role={role} />
            </div>

            <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 mb-6">
              <WeeklyChart days={data.weeklyActivity} />
              <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8] space-y-3">
                <h2 className="font-bold text-base">Perlu ditangani</h2>
                <AlertRow icon={Clock} label={`Resep menunggu lebih dari ${data.limits.reviewSlaHours} jam`} count={k.overdueRecipes} href="/recipes" role={role} />
                <AlertRow icon={AlertTriangle} label="Usulan warung baru" count={k.pendingWarungProposals} href="/warungs" role={role} />
                <AlertRow icon={Headset} label="Tiket bantuan terbuka" count={k.openTickets} href="/support" role={role} />
                <p className="text-xs text-[#64746B] pt-2">
                  {k.publishedRecipes} resep terbit · {k.totalWarungs} warung · {k.totalIngredients} bahan
                </p>
              </div>
            </div>

            {role === 'SUPER_ADMIN' && (
              <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8]">
                <div className="flex items-center justify-between mb-4">
                  <h2 className="font-bold text-base">Aktivitas admin terbaru</h2>
                  <Link href="/settings" className="text-xs font-semibold text-[#0A835D] hover:underline">Lihat semua</Link>
                </div>
                <div className="overflow-x-auto">
                  <table className="w-full text-sm">
                    <thead>
                      <tr className="text-left text-xs text-[#64746B] border-b border-[#ECEFED]">
                        <th className="py-2 pr-4">Admin</th>
                        <th className="py-2 pr-4">Aksi</th>
                        <th className="py-2">Waktu</th>
                      </tr>
                    </thead>
                    <tbody>
                      {data.recentAudit.map((log: any) => (
                        <tr key={log.id} className="border-b border-[#F3F5F4] last:border-0">
                          <td className="py-2.5 pr-4 font-medium">{log.admin_name}</td>
                          <td className="py-2.5 pr-4"><Pill text={label(log.action)} /></td>
                          <td className="py-2.5 text-xs text-[#64746B] whitespace-nowrap">{formatTime(log.created_at)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </div>
            )}
          </>
        )}
      </DataState>
    </AdminShell>
  );
}

function WeeklyChart({ days }: { days: Day[] }) {
  // Satu skala untuk kedua batang supaya tingginya bisa dibandingkan.
  const max = Math.max(1, ...days.flatMap((d) => [d.expenses, d.recipes]));
  const height = (n: number) => (n === 0 ? '2px' : `${(n / max) * 100}%`);
  return (
    <div className="lg:col-span-2 bg-white rounded-2xl p-6 border border-[#E7EBE8]">
      <h2 className="font-bold text-base">Aktivitas 7 hari terakhir</h2>
      <div className="flex items-center gap-4 mt-2 mb-6 text-xs text-[#64746B]">
        <span className="flex items-center gap-1.5"><span className="w-3 h-3 rounded bg-[#0A835D]" /> Catatan pengeluaran</span>
        <span className="flex items-center gap-1.5"><span className="w-3 h-3 rounded bg-[#F5B700]" /> Resep baru</span>
      </div>
      <div className="flex gap-2 sm:gap-4">
        {days.map((day) => {
          const date = new Date(`${day.date}T00:00:00`);
          return (
            <div key={day.date} className="flex-1 flex flex-col items-center gap-2" title={`${day.expenses} catatan pengeluaran, ${day.recipes} resep baru`}>
              <div className="w-full flex items-end justify-center gap-1 h-36">
                <Bar value={day.expenses} height={height(day.expenses)} color="bg-[#0A835D]" />
                <Bar value={day.recipes} height={height(day.recipes)} color="bg-[#F5B700]" />
              </div>
              <span className="text-xs font-medium text-[#64746B] text-center">
                {date.toLocaleDateString('id-ID', { weekday: 'short' })}
                <span className="block text-[10px] font-normal">{date.toLocaleDateString('id-ID', { day: 'numeric', month: 'short' })}</span>
              </span>
            </div>
          );
        })}
      </div>
    </div>
  );
}

function Bar({ value, height, color }: { value: number; height: string; color: string }) {
  return (
    <div className="flex-1 max-w-[18px] h-full flex flex-col justify-end items-center">
      <span className="text-[10px] text-[#64746B] mb-0.5">{value || ''}</span>
      <div className="w-full h-full flex items-end min-h-0">
        <div className={`w-full rounded-t ${color}`} style={{ height }} />
      </div>
    </div>
  );
}

function KpiCard({ icon: Icon, label: text, value, tone, href, role }: any) {
  const tones: Record<string, string> = {
    emerald: 'bg-[#EAF8F3] text-[#0A835D]',
    amber: 'bg-amber-50 text-amber-700',
    rose: 'bg-rose-50 text-rose-700',
    blue: 'bg-sky-50 text-sky-700',
  };
  const card = 'block h-full bg-white rounded-2xl p-5 border border-[#E7EBE8]';
  const inner = (
    <>
      <div className={`w-10 h-10 rounded-xl flex items-center justify-center mb-3 ${tones[tone]}`}>
        <Icon className="w-5 h-5" />
      </div>
      <div className="text-2xl font-extrabold">{value}</div>
      <div className="text-xs text-[#64746B] mt-0.5">{text}</div>
    </>
  );
  return canOpen(role, href)
    ? <Link href={href} className={`${card} hover:border-[#0A835D]/40 transition`}>{inner}</Link>
    : <div className={card}>{inner}</div>;
}

function AlertRow({ icon: Icon, label: text, count, href, role }: any) {
  const row = 'flex items-center justify-between gap-3 p-3 rounded-xl bg-[#F8F9F8]';
  const inner = (
    <>
      <span className="flex items-center gap-2.5 text-xs font-medium text-[#3A4640]">
        <Icon className="w-4 h-4 shrink-0 text-[#0A835D]" />
        {text}
      </span>
      <span className="text-xs font-bold px-2 py-0.5 rounded-full bg-white border border-[#DCE3DE]">{count}</span>
    </>
  );
  return canOpen(role, href)
    ? <Link href={href} className={`${row} hover:bg-[#EAF8F3] transition`}>{inner}</Link>
    : <div className={row}>{inner}</div>;
}
