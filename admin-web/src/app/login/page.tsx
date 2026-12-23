'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import { Leaf, ArrowRight, Lock, Mail } from 'lucide-react';
import { apiFetch, getAdminToken, saveAdminSession } from '@/lib/api';

export default function AdminLoginPage() {
  const router = useRouter();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    if (getAdminToken()) router.replace('/');
    else if (window.location.search.includes('berakhir=1')) setError('Sesimu berakhir. Silakan masuk lagi.');
  }, [router]);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = await apiFetch('/auth/login', {
        method: 'POST',
        body: JSON.stringify({ email: email.trim(), password }),
      });
      const role = res.user?.role;
      if (!['MODERATOR', 'DATA_ADMIN', 'SUPER_ADMIN'].includes(role)) {
        setError('Akun ini tidak punya akses ke panel admin.');
        return;
      }
      saveAdminSession(res, {
        id: res.user.id,
        name: res.user.fullName,
        email: res.user.email,
        role,
      });
      router.replace('/');
    } catch (err: any) {
      setError(err.message || 'Gagal masuk.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-[#F8F7F3] p-6">
      <div className="w-full max-w-md bg-white rounded-3xl p-8 shadow-sm border border-[#E7EBE8]">
        <div className="flex items-center gap-3 mb-6">
          <div className="w-11 h-11 rounded-2xl bg-[#0A835D] text-white flex items-center justify-center">
            <Leaf className="w-6 h-6" />
          </div>
          <div>
            <h1 className="text-xl font-bold">Pangora Admin</h1>
            <p className="text-xs text-[#64746B]">Masuk untuk mengelola Pangora</p>
          </div>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          <div>
            <label htmlFor="email" className="block text-xs font-semibold text-[#3A4640] mb-1.5">Email</label>
            <div className="relative">
              <Mail className="w-4 h-4 text-[#87948D] absolute left-3.5 top-3.5" />
              <input
                type="email"
                id="email"
                autoComplete="username"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
                className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-[#DCE3DE] text-sm focus:outline-none focus:ring-2 focus:ring-[#0A835D]/30"
              />
            </div>
          </div>

          <div>
            <label htmlFor="password" className="block text-xs font-semibold text-[#3A4640] mb-1.5">Kata Sandi</label>
            <div className="relative">
              <Lock className="w-4 h-4 text-[#87948D] absolute left-3.5 top-3.5" />
              <input
                type="password"
                id="password"
                autoComplete="current-password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                className="w-full pl-10 pr-4 py-2.5 rounded-xl border border-[#DCE3DE] text-sm focus:outline-none focus:ring-2 focus:ring-[#0A835D]/30"
              />
            </div>
          </div>

          {error && (
            <div role="alert" className="text-xs text-red-700 bg-red-50 border border-red-200 rounded-xl px-3 py-2">
              {error}
            </div>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full bg-[#0A835D] hover:bg-[#086B4C] text-white font-semibold py-3 rounded-xl flex items-center justify-center gap-2 transition disabled:opacity-60"
          >
            {loading ? 'Memproses...' : 'Masuk ke Panel Admin'}
            <ArrowRight className="w-4 h-4" />
          </button>
        </form>
      </div>
    </div>
  );
}
