'use client';

import { useState } from 'react';
import AdminShell from '@/components/AdminShell';
import { DataState, inputClass, Pill, useFeedback } from '@/components/ui';
import { apiFetch, getAdminUser } from '@/lib/api';
import { label } from '@/lib/labels';
import { useAdminData, useDebounced } from '@/lib/useAdminData';

const ROLES = ['USER', 'CREATOR', 'MODERATOR', 'DATA_ADMIN', 'SUPER_ADMIN'];

const STATUS_ACTIONS: Record<string, { button: string; title: string; message: string; done: string; danger?: boolean; style: string }> = {
  ACTIVE: { button: 'Aktifkan', title: 'Aktifkan akun?', message: 'bisa memakai aplikasi seperti biasa lagi.', done: 'aktif kembali.', style: 'bg-[#EAF8F3] text-[#0A835D]' },
  WARNED: { button: 'Peringati', title: 'Kirim peringatan?', message: 'akan menerima notifikasi peringatan dan tetap bisa memakai aplikasi.', done: 'diperingati.', style: 'bg-amber-50 text-amber-800' },
  BLOCKED: { button: 'Blokir', title: 'Blokir akun?', message: 'langsung keluar dari semua perangkat dan tidak bisa masuk lagi sampai diaktifkan.', done: 'diblokir.', danger: true, style: 'bg-red-50 text-red-700' },
};

export default function AdminUsersPage() {
  const [q, setQ] = useState('');
  const [roleFilter, setRoleFilter] = useState('');
  const search = useDebounced(q.trim());
  const params = new URLSearchParams();
  if (search) params.set('q', search);
  if (roleFilter) params.set('role', roleFilter);
  const { data, error, loading, reload } = useAdminData(`/admin/users?${params}`);
  const { confirm } = useFeedback();
  const me = getAdminUser();
  const isSuper = me?.role === 'SUPER_ADMIN';
  const users: any[] = data?.users || [];

  const changeStatus = (u: any, status: string) => {
    const act = STATUS_ACTIONS[status];
    confirm({
      title: act.title,
      message: `${u.full_name} ${act.message}`,
      confirmText: act.button,
      danger: act.danger,
      action: async () => {
        await apiFetch(`/admin/users/${u.id}/status`, { method: 'PATCH', body: JSON.stringify({ accountStatus: status }) });
        await reload();
        return `${u.full_name} ${act.done}`;
      },
    });
  };

  const changeRole = (u: any, role: string) =>
    confirm({
      title: 'Ubah peran?',
      message: `${u.full_name} berubah dari ${label(u.role)} menjadi ${label(role)}. Hak aksesnya langsung menyesuaikan.`,
      confirmText: 'Ubah peran',
      action: async () => {
        await apiFetch(`/admin/users/${u.id}/role`, { method: 'PATCH', body: JSON.stringify({ role }) });
        await reload();
        return `${u.full_name} sekarang ${label(role)}.`;
      },
    });

  return (
    <AdminShell title="Pengguna" subtitle={isSuper ? 'Kelola status dan peran akun.' : 'Kelola status akun pengguna.'}>
      <div className="mb-4 flex flex-wrap gap-3">
        <div className="w-full sm:w-72">
          <input value={q} onChange={(e) => setQ(e.target.value)} aria-label="Cari pengguna" placeholder="Cari nama atau email..." className={inputClass} />
        </div>
        <div className="w-44">
          <select value={roleFilter} onChange={(e) => setRoleFilter(e.target.value)} aria-label="Saring peran" className={inputClass}>
            <option value="">Semua peran</option>
            {ROLES.map((r) => <option key={r} value={r}>{label(r)}</option>)}
          </select>
        </div>
      </div>
      <DataState loading={loading} error={error} empty={users.length === 0} emptyText="Tidak ada pengguna yang cocok." onRetry={reload}>
        <div className="bg-white rounded-2xl border border-[#E7EBE8] overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-xs text-[#64746B] border-b border-[#ECEFED] bg-[#FAFBFA]">
                <th className="py-3 px-4">Pengguna</th>
                <th className="py-3 px-4">Peran</th>
                <th className="py-3 px-4">Resep</th>
                <th className="py-3 px-4">Status</th>
                <th className="py-3 px-4">Tindakan</th>
              </tr>
            </thead>
            <tbody>
              {users.map((u) => {
                const isMe = u.email === me?.email;
                const isAdmin = !['USER', 'CREATOR'].includes(u.role);
                const locked = isMe || (isAdmin && !isSuper);
                return (
                  <tr key={u.id} className="border-b border-[#F3F5F4] last:border-0">
                    <td className="py-3 px-4">
                      <div className="font-semibold">{u.full_name}{isMe && <span className="text-[#64746B] font-normal"> (kamu)</span>}</div>
                      <div className="text-xs text-[#64746B]">{u.email}</div>
                    </td>
                    <td className="py-3 px-4">
                      {isSuper && !isMe ? (
                        <select value={u.role} onChange={(e) => changeRole(u, e.target.value)} aria-label={`Peran ${u.full_name}`} className="px-2 py-1 rounded-lg border border-[#DCE3DE] bg-white text-xs">
                          {ROLES.map((r) => <option key={r} value={r}>{label(r)}</option>)}
                        </select>
                      ) : <Pill code={u.role} />}
                    </td>
                    <td className="py-3 px-4">{u.recipe_count}</td>
                    <td className="py-3 px-4"><Pill code={u.account_status} /></td>
                    <td className="py-3 px-4">
                      {locked ? <span className="text-xs text-[#64746B]">{isMe ? 'Akunmu sendiri' : 'Khusus Super Admin'}</span> : (
                        <div className="flex gap-2">
                          {Object.entries(STATUS_ACTIONS).filter(([s]) => s !== u.account_status).map(([s, act]) => (
                            <button key={s} onClick={() => changeStatus(u, s)} className={`text-xs px-2.5 py-1 rounded-lg font-semibold ${act.style}`}>{act.button}</button>
                          ))}
                        </div>
                      )}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </DataState>
    </AdminShell>
  );
}
