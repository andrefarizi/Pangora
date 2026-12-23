'use client';

import AdminShell from '@/components/AdminShell';
import { dangerButton, DataState, Pill, plainButton, useFeedback } from '@/components/ui';
import { apiFetch, formatTime } from '@/lib/api';
import { label } from '@/lib/labels';
import { useAdminData } from '@/lib/useAdminData';

export default function AdminReportsPage() {
  const { data, error, loading, reload } = useAdminData('/admin/reports');
  const { confirm } = useFeedback();
  const reports: any[] = data?.reports || [];

  const handle = (rep: any, hide: boolean) => {
    const target = label(rep.target_type).toLowerCase();
    confirm({
      title: hide ? `Sembunyikan ${target}?` : 'Abaikan laporan?',
      message: hide ? `Isi ini tidak akan terlihat lagi oleh pengguna: "${rep.target_preview}"` : `Laporan ditutup dan ${target} tetap tampil.`,
      confirmText: hide ? 'Sembunyikan' : 'Abaikan laporan',
      danger: hide,
      action: async () => {
        const res = await apiFetch(`/admin/reports/${rep.id}`, {
          method: 'PATCH',
          body: JSON.stringify({
            status: hide ? 'RESOLVED' : 'DISMISSED',
            hideContent: hide,
            resolutionNote: hide ? 'Ditindak moderator' : 'Tidak melanggar panduan',
          }),
        });
        await reload();
        if (!hide) return 'Laporan diabaikan.';
        return res.contentHidden ? `${label(rep.target_type)} disembunyikan.` : `Laporan selesai. ${label(rep.target_type)} itu memang sudah tidak tampil.`;
      },
    });
  };

  return (
    <AdminShell title="Laporan Komunitas" subtitle="Komentar, recook, dan ulasan yang dilaporkan pengguna.">
      <DataState loading={loading} error={error} empty={reports.length === 0} emptyText="Belum ada laporan." onRetry={reload}>
        <div className="space-y-3">
          {reports.map((rep) => (
            <div key={rep.id} className="bg-white rounded-2xl p-5 border border-[#E7EBE8] flex flex-wrap items-center justify-between gap-4">
              <div className="space-y-1.5 max-w-xl min-w-0">
                <div className="flex flex-wrap items-center gap-2">
                  <Pill text={label(rep.target_type)} tone="gray" />
                  <Pill code={rep.status} />
                  <span className="text-xs text-[#64746B]">{rep.reporter_name || 'Pengguna'} · {formatTime(rep.created_at)}</span>
                </div>
                <div className="text-sm font-semibold">{rep.reason}</div>
                {rep.target_preview && <div className="text-xs text-[#64746B] bg-[#F8F9F8] px-3 py-2 rounded-lg break-words">“{rep.target_preview}”</div>}
                {rep.resolution_note && <div className="text-xs text-[#64746B]">Keputusan: {rep.resolution_note}</div>}
              </div>
              {rep.status === 'PENDING' && (
                <div className="flex gap-2">
                  <button onClick={() => handle(rep, true)} className={dangerButton}>Sembunyikan</button>
                  <button onClick={() => handle(rep, false)} className={plainButton}>Abaikan</button>
                </div>
              )}
            </div>
          ))}
        </div>
      </DataState>
    </AdminShell>
  );
}
