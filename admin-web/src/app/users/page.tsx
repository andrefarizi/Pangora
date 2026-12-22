'use client';

import { useEffect, useState } from 'react';
import AdminShell from '@/components/AdminShell';
import { apiFetch } from '@/lib/api';

export default function AdminUsersPage() {
  const [users, setUsers] = useState<any[]>([]);
  const [q, setQ] = useState('');

  const load = () => apiFetch(`/admin/users${q ? `?q=${encodeURIComponent(q)}` : ''}`).then((r) => setUsers(r.users || []));
  useEffect(() => { load(); }, [q]);

  const updateStatus = async (id: string, accountStatus: string) => {
    await apiFetch(`/admin/users/${id}/status`, { method: 'PATCH', body: JSON.stringify({ accountStatus }) });
    load();
  };

  return (
    <AdminShell title="Pengguna & Kreator (A5)" subtitle="Kelola status akun, peran, dan kontribusi resep.">
      <div className="mb-4">
        <input
          value={q}
          onChange={(e) => setQ(e.target.value)}
          placeholder="Cari nama atau email pengguna..."
          className="px-4 py-2 rounded-xl border border-[#DCE3DE] bg-white text-sm w-72"
        />
      </div>
      <div className="bg-white rounded-2xl border border-[#E7EBE8] overflow-x-auto">
        <table className="w-full text-sm">
          <thead>
            <tr className="text-left text-xs text-[#64746B] border-b border-[#ECEFED] bg-[#FAFBFA]">
              <th className="py-3 px-4">Nama</th>
              <th className="py-3 px-4">Email</th>
              <th className="py-3 px-4">Peran</th>
              <th className="py-3 px-4">Resep</th>
              <th className="py-3 px-4">Status</th>
              <th className="py-3 px-4">Tindakan</th>
            </tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id} className="border-b border-[#F3F5F4] last:border-0">
                <td className="py-3 px-4 font-semibold">{u.full_name}</td>
                <td className="py-3 px-4 text-[#64746B]">{u.email}</td>
                <td className="py-3 px-4"><span className="px-2 py-0.5 rounded-full text-[11px] font-bold bg-[#EAF8F3] text-[#0A835D]">{u.role}</span></td>
                <td className="py-3 px-4">{u.recipe_count}</td>
                <td className="py-3 px-4">
                  <span className={`px-2 py-0.5 rounded-full text-[11px] font-bold ${u.account_status === 'ACTIVE' ? 'bg-green-100 text-green-700' : u.account_status === 'WARNED' ? 'bg-amber-100 text-amber-800' : 'bg-red-100 text-red-700'}`}>
                    {u.account_status}
                  </span>
                </td>
                <td className="py-3 px-4 flex gap-2">
                  <button onClick={() => updateStatus(u.id, 'ACTIVE')} className="text-xs px-2 py-1 rounded-lg bg-[#EAF8F3] text-[#0A835D] font-semibold">Aktifkan</button>
                  <button onClick={() => updateStatus(u.id, 'WARNED')} className="text-xs px-2 py-1 rounded-lg bg-amber-50 text-amber-700 font-semibold">Peringati</button>
                  <button onClick={() => updateStatus(u.id, 'BLOCKED')} className="text-xs px-2 py-1 rounded-lg bg-red-50 text-red-600 font-semibold">Blokir</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </AdminShell>
  );
}
