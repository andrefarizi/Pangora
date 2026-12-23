'use client';

import { useState } from 'react';
import { Send } from 'lucide-react';
import AdminShell from '@/components/AdminShell';
import { DataState, Field, inputClass, Pill, plainButton, primaryButton, useFeedback } from '@/components/ui';
import { apiFetch, formatTime } from '@/lib/api';
import { useAdminData } from '@/lib/useAdminData';

const TARGETS: Record<string, string> = { ALL: 'semua pengguna dan kreator', USER: 'pengguna saja', CREATOR: 'kreator saja' };

export default function AdminSupportPage() {
  const history = useAdminData('/admin/notifications/broadcasts');
  const queue = useAdminData('/admin/tickets');
  const { confirm } = useFeedback();
  const [form, setForm] = useState({ targetRole: 'ALL', title: '', body: '' });
  const broadcasts: any[] = history.data?.broadcasts || [];
  const tickets: any[] = queue.data?.tickets || [];

  const sendBroadcast = (e: React.FormEvent) => {
    e.preventDefault();
    confirm({
      title: 'Kirim broadcast?',
      message: `"${form.title.trim()}" dikirim ke ${TARGETS[form.targetRole]} dan tidak bisa ditarik kembali.`,
      confirmText: 'Kirim',
      action: async () => {
        const res = await apiFetch('/admin/notifications/broadcast', { method: 'POST', body: JSON.stringify(form) });
        setForm({ targetRole: 'ALL', title: '', body: '' });
        await history.reload();
        return `Terkirim ke ${res.recipients} orang.`;
      },
    });
  };

  const reply = (t: any) =>
    confirm({
      title: 'Balas dan selesaikan tiket',
      message: t.user_id ? `Balasan masuk ke notifikasi ${t.user_email}.` : `Pengirim ${t.user_email} tidak punya akun, jadi balasan hanya tersimpan di sini.`,
      confirmText: 'Kirim balasan',
      inputLabel: 'Balasan',
      action: async (adminReply) => {
        await apiFetch(`/admin/tickets/${t.id}`, { method: 'PATCH', body: JSON.stringify({ status: 'RESOLVED', adminReply }) });
        await queue.reload();
        return 'Balasan terkirim dan tiket selesai.';
      },
    });

  return (
    <AdminShell title="Broadcast & Tiket" subtitle="Kirim pengumuman ke aplikasi dan jawab pertanyaan pengguna.">
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 items-start">
        <section className="bg-white rounded-2xl p-6 border border-[#E7EBE8] space-y-3">
          <h2 className="font-bold">Tiket bantuan</h2>
          <DataState loading={queue.loading} error={queue.error} empty={tickets.length === 0} emptyText="Belum ada tiket." onRetry={queue.reload}>
            {tickets.map((t) => (
              <div key={t.id} className="p-4 rounded-xl border border-[#E7EBE8] space-y-1.5">
                <div className="flex justify-between items-start gap-3">
                  <span className="font-semibold text-sm">{t.subject}</span>
                  <Pill code={t.status} />
                </div>
                <div className="text-xs text-[#64746B]">{t.user_email} · {formatTime(t.created_at)}</div>
                <p className="text-sm text-[#3A4640] whitespace-pre-wrap break-words">{t.message}</p>
                {t.admin_reply && <p className="text-xs bg-[#EAF8F3] text-[#0A6B4C] rounded-lg px-3 py-2">Balasan: {t.admin_reply}</p>}
                {t.status !== 'RESOLVED' && <button onClick={() => reply(t)} className={`${plainButton} mt-2`}>Balas</button>}
              </div>
            ))}
          </DataState>
        </section>

        <section className="bg-white rounded-2xl p-6 border border-[#E7EBE8] space-y-4">
          <h2 className="font-bold">Kirim broadcast</h2>
          <form onSubmit={sendBroadcast} className="space-y-3">
            <Field label="Penerima">
              <select value={form.targetRole} onChange={(e) => setForm({ ...form, targetRole: e.target.value })} className={inputClass}>
                <option value="ALL">Semua pengguna dan kreator</option>
                <option value="USER">Pengguna saja</option>
                <option value="CREATOR">Kreator saja</option>
              </select>
            </Field>
            <Field label="Judul"><input required minLength={2} maxLength={120} value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} className={inputClass} /></Field>
            <Field label="Isi pesan" hint={`${form.body.length}/500`}>
              <textarea required minLength={4} maxLength={500} rows={3} value={form.body} onChange={(e) => setForm({ ...form, body: e.target.value })} className={inputClass} />
            </Field>
            <button type="submit" disabled={!form.title.trim() || !form.body.trim()} className={`${primaryButton} w-full flex items-center justify-center gap-2`}>
              <Send className="w-4 h-4" /> Kirim
            </button>
          </form>
          <div className="pt-4 border-t border-[#ECEFED] space-y-2">
            <h3 className="text-sm font-semibold">Riwayat</h3>
            {history.error ? <p className="text-xs text-red-700">{history.error}</p> : broadcasts.length === 0 && <p className="text-xs text-[#64746B]">{history.loading ? 'Memuat...' : 'Belum pernah mengirim broadcast.'}</p>}
            {broadcasts.map((b) => (
              <div key={b.id} className="text-xs bg-[#F8F9F8] p-3 rounded-xl">
                <div className="font-semibold">{b.title}</div>
                <div className="text-[#64746B] break-words">{b.body}</div>
                <div className="text-[#64746B] mt-1">{b.recipient_count} penerima · {formatTime(b.created_at)}</div>
              </div>
            ))}
          </div>
        </section>
      </div>
    </AdminShell>
  );
}
