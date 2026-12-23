'use client';

import { useCallback, useEffect, useRef, useState } from 'react';
import { apiFetch } from './api';

/** Memuat data panel. Jawaban lama diabaikan bila filter sudah berubah sebelum jawabannya datang. */
export function useAdminData<T = any>(path: string) {
  const [data, setData] = useState<T | null>(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);
  const latest = useRef(0);

  const reload = useCallback(async () => {
    const current = ++latest.current;
    setLoading(true);
    try {
      const result = await apiFetch<T>(path);
      if (current !== latest.current) return;
      setData(result);
      setError('');
    } catch (err: any) {
      if (current === latest.current) setError(err.message);
    } finally {
      if (current === latest.current) setLoading(false);
    }
  }, [path]);

  useEffect(() => {
    reload();
  }, [reload]);

  return { data, error, loading, reload };
}

/** Menunda pencarian sampai admin berhenti mengetik. */
export function useDebounced<T>(value: T, delay = 300): T {
  const [settled, setSettled] = useState(value);
  useEffect(() => {
    const timer = setTimeout(() => setSettled(value), delay);
    return () => clearTimeout(timer);
  }, [value, delay]);
  return settled;
}
