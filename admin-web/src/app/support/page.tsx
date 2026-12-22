'use client';

import { useEffect, useState } from 'react';
import { Send } from 'lucide-react';
import AdminShell from '@/components/AdminShell';
import { apiFetch } from '@/lib/api';

export default function AdminSupportPage() {
  const [broadcasts, setBroadcasts] = useState<any[]>([]);
  const [tickets, setTickets] = useState<any[]>([]);
  const [title, setTitle] = useState('');
  const [body, setBody] = useState('');
  const [targetRole, setTargetRole] = useState('ALL');
  const [sentMsg, setSentMsg] = useState('');

  const load = () => {
    apiFetch('/admin/notifications/broadcasts').then((r) => setBroadcasts(r.broadcasts || []));
    apiFetch('/admin/tickets').then((r) => setTickets(r.tickets || []));
  };
  useEffect(() => { load(); }, []);

  const sendBroadcast = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim() || !body.trim()) return;
    const res = await apiFetch('/admin/notifications/broadcast', {
      method: 'POST',
      body: JSON.stringify({ targetRole, title, body }),
    });
    setSentMsg(`Notifikasi terkirim ke ${res.recipients} pengguna!`);
    setTitle('');
    setBody('');
    load();
  };

  const resolveTicket = async (id: string) => {
    await apiFetch(`/admin/tickets/${id}`, {
      method: 'PATCH',
      body: JSON.stringify({ status: 'RESOLVED', adminReply: 'Terima kasih laporannya, data sudah kami perbarui.' }),
    });
    load();
  };

  return (
    <AdminShell title="Broadcast Notifikasi & Tiket Bantuan (A9)" subtitle="Kirim pengumuman langsung ke kotak notifikasi HP pengguna dan tanggapi tiket dukungan.">
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8] space-y-4">
          <h2 className="font-bold">Kirim Broadcast Notifikasi</h2>
          {sentMsg && <div className="text-xs bg-[#EAF8F3] text-[#0A835D] font-semibold px-3 py-2 rounded-xl">{sentMsg}</div>}
          <form onSubmit={sendBroadcast} className="space-y-3">
            <select value={targetRole} onChange={(e) => setTargetRole(e.target.value)} className="w-full px-3 py-2 rounded-xl border border-[#DCE3DE] text-sm bg-white">
              <option value="ALL">Semua Pengguna & Kreator</option>
              <option value="USER">Hanya Pengguna</option>
              <option value="CREATOR">Hanya Kreator</option>
            </select>
            <input value={title} onChange={(e) => setTitle(e.target.value)} placeholder="Judul notifikasi" className="w-full px-3 py-2 rounded-xl border border-[#DCE3DE] text-sm" />
            <textarea value={body} onChange={(e) => setBody(e.target.value)} rows={3} placeholder="Isi pesan broadcast..." className="w-full px-3 py-2 rounded-xl border border-[#DCE3DE] text-sm" />
            <button type="submit" className="w-full py-2.5 rounded-xl bg-[#0A835D] text-white font-semibold text-sm flex items-center justify-center gap-2">
              <Send className="w-4 h-4" /> Kirim ke Pengguna
            </button>
          </form>

          <div className="pt-3 border-t border-[#ECEFED] space-y-2">
            <h3 className="text-xs font-bold text-[#64746B]">Riwayat Broadcast</h3>
            {broadcasts.map((b) => (
              <div key={b.id} className="text-xs bg-[#F8F9F8] p-3 rounded-xl">
                <div className="font-semibold">{b.title} <span className="text-[#0A835D]">({b.recipient_count} penerima)</span></div>
                <div className="text-[#64746B]">{b.body}</div>
              </div>
            ))}
          </div>
        </div>

        <div className="bg-white rounded-2xl p-6 border border-[#E7EBE8] space-y-3">
          <h2 className="font-bold">Tiket Pusat Bantuan</h2>
          {tickets.map((t) => (
            <div key={t.id} className="p-4 rounded-xl border border-[#E7EBE8] space-y-1.5">
              <div className="flex justify-between items-center">
                <span className="font-semibold text-sm">{t.subject}</span>
                <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold ${t.status === 'OPEN' ? 'bg-amber-100 text-amber-800' : 'bg-[#D6F2E9] text-[#0A835D]'}`}>
                  {t.status}
                </span>
              </div>
              <div className="text-xs text-[#64746B]">{t.user_email}</div>
              <div className="text-xs text-[#3A4640]">{t.message}</div>
              {t.status !== 'RESOLVED' && (
                <button onClick={() => resolveTicket(t.id)} className="mt-2 px-3 py-1.5 rounded-lg bg-[#EAF8F3] text-[#0A835D] text-xs font-semibold">
                  Tandai Selesai & Balas
                </button>
              )}
            </div>
          ))}
        </div>
      </div>
    </AdminShell>
  );
}
