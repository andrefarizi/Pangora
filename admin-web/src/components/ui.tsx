'use client';

import { createContext, useCallback, useContext, useEffect, useRef, useState } from 'react';
import { CheckCircle2, XCircle } from 'lucide-react';
import { label } from '@/lib/labels';

export const inputClass =
  'w-full px-3 py-2 rounded-xl border border-[#DCE3DE] bg-white text-sm focus:outline-none focus:ring-2 focus:ring-[#0A835D]/30';
export const primaryButton =
  'px-4 py-2 rounded-xl bg-[#0A835D] hover:bg-[#086B4C] text-white text-sm font-semibold transition disabled:opacity-50 disabled:cursor-not-allowed';
export const plainButton =
  'px-4 py-2 rounded-xl border border-[#DCE3DE] bg-white hover:bg-[#F3F5F4] text-sm font-semibold transition disabled:opacity-50 disabled:cursor-not-allowed';
export const dangerButton =
  'px-4 py-2 rounded-xl bg-red-600 hover:bg-red-700 text-white text-sm font-semibold transition disabled:opacity-50 disabled:cursor-not-allowed';

const TONES = {
  green: 'bg-[#D6F2E9] text-[#0A835D]',
  amber: 'bg-amber-100 text-amber-800',
  red: 'bg-red-100 text-red-700',
  gray: 'bg-gray-100 text-gray-700',
};

const CODE_TONES: Record<string, keyof typeof TONES> = {
  IN_REVIEW: 'amber', PENDING: 'amber', OPEN: 'amber', IN_PROGRESS: 'amber', WARNED: 'amber',
  REJECTED: 'red', BLOCKED: 'red',
  DRAFT: 'gray', DISMISSED: 'gray', USER: 'gray',
};

export function Pill({ code, text, tone }: { code?: string; text?: string; tone?: keyof typeof TONES }) {
  const color = TONES[tone || CODE_TONES[code || ''] || 'green'];
  return <span className={`inline-block whitespace-nowrap px-2.5 py-0.5 rounded-full text-[11px] font-bold ${color}`}>{text || label(code)}</span>;
}

export function Field({ label: text, hint, children }: { label: string; hint?: string; children: React.ReactNode }) {
  return (
    <label className="block">
      <span className="block text-xs font-semibold text-[#4B5851] mb-1">{text}</span>
      {children}
      {hint && <span className="block text-[11px] text-[#64746B] mt-1">{hint}</span>}
    </label>
  );
}

/** Keadaan memuat, gagal, dan kosong yang sama di semua halaman. */
export function DataState({ loading, error, empty, emptyText, onRetry, children }: {
  loading: boolean;
  error: string;
  empty: boolean;
  emptyText: string;
  onRetry: () => void;
  children: React.ReactNode;
}) {
  if (error) {
    return (
      <div className="bg-red-50 border border-red-200 text-red-700 rounded-2xl px-5 py-4 text-sm flex flex-wrap items-center justify-between gap-3" role="alert">
        <span>{error}</span>
        <button onClick={onRetry} className={plainButton}>Coba lagi</button>
      </div>
    );
  }
  if (empty) {
    return (
      <div className="bg-white border border-[#E7EBE8] rounded-2xl py-10 px-6 text-center text-sm text-[#64746B]">
        {loading ? 'Memuat data...' : emptyText}
      </div>
    );
  }
  return <>{children}</>;
}

export function Modal({ title, onClose, children }: { title: string; onClose: () => void; children: React.ReactNode }) {
  const box = useRef<HTMLDivElement>(null);
  const close = useRef(onClose);
  close.current = onClose;
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => e.key === 'Escape' && close.current();
    window.addEventListener('keydown', onKey);
    box.current?.querySelector<HTMLElement>('input, textarea, select, button')?.focus();
    return () => window.removeEventListener('keydown', onKey);
  }, []);
  return (
    <div className="fixed inset-0 z-50 bg-black/40 flex items-center justify-center p-4" onMouseDown={(e) => e.target === e.currentTarget && onClose()}>
      <div ref={box} role="dialog" aria-modal="true" aria-label={title} className="bg-white rounded-2xl p-6 w-full max-w-md max-h-[90vh] overflow-y-auto shadow-xl">
        <h2 className="font-bold text-lg mb-3">{title}</h2>
        {children}
      </div>
    </div>
  );
}

type ConfirmOptions = {
  title: string;
  message: string;
  confirmText: string;
  danger?: boolean;
  /** Bila diisi, admin wajib menulis sesuatu; teksnya diteruskan ke action. */
  inputLabel?: string;
  action: (input: string) => Promise<string | void>;
};

type Feedback = {
  notify: (message: string, isError?: boolean) => void;
  confirm: (options: ConfirmOptions) => void;
};

const FeedbackContext = createContext<Feedback>({ notify: () => {}, confirm: () => {} });
export const useFeedback = () => useContext(FeedbackContext);

export function FeedbackProvider({ children }: { children: React.ReactNode }) {
  const [toast, setToast] = useState<{ message: string; isError: boolean } | null>(null);
  const [dialog, setDialog] = useState<ConfirmOptions | null>(null);
  const timer = useRef<ReturnType<typeof setTimeout>>(undefined);

  const notify = useCallback((message: string, isError = false) => {
    clearTimeout(timer.current);
    setToast({ message, isError });
    timer.current = setTimeout(() => setToast(null), isError ? 6000 : 3500);
  }, []);
  const [value] = useState<Feedback>(() => ({ notify, confirm: setDialog }));

  return (
    <FeedbackContext.Provider value={value}>
      {children}
      {dialog && <ConfirmDialog options={dialog} onClose={() => setDialog(null)} notify={notify} />}
      {toast && (
        <div
          role="status"
          className={`fixed bottom-6 left-1/2 -translate-x-1/2 z-[60] max-w-[90vw] flex items-center gap-2 px-4 py-3 rounded-xl text-white text-sm font-semibold shadow-lg ${toast.isError ? 'bg-red-600' : 'bg-[#0A835D]'}`}
        >
          {toast.isError ? <XCircle className="w-4 h-4 shrink-0" /> : <CheckCircle2 className="w-4 h-4 shrink-0" />}
          {toast.message}
        </div>
      )}
    </FeedbackContext.Provider>
  );
}

function ConfirmDialog({ options, onClose, notify }: { options: ConfirmOptions; onClose: () => void; notify: Feedback['notify'] }) {
  const [input, setInput] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (busy) return;
    if (options.inputLabel && !input.trim()) {
      setError(`${options.inputLabel} wajib diisi.`);
      return;
    }
    setBusy(true);
    try {
      const message = await options.action(input.trim());
      onClose();
      if (message) notify(message);
    } catch (err: any) {
      setError(err.message);
      setBusy(false);
    }
  };

  return (
    <Modal title={options.title} onClose={() => !busy && onClose()}>
      <form onSubmit={submit} className="space-y-4">
        <p className="text-sm text-[#4B5851]">{options.message}</p>
        {options.inputLabel && (
          <Field label={options.inputLabel}>
            <textarea value={input} onChange={(e) => { setInput(e.target.value); setError(''); }} rows={3} maxLength={400} className={inputClass} />
          </Field>
        )}
        {error && <p role="alert" className="text-xs text-red-700 bg-red-50 border border-red-200 rounded-xl px-3 py-2">{error}</p>}
        <div className="flex justify-end gap-2">
          <button type="button" onClick={onClose} disabled={busy} className={plainButton}>Batal</button>
          <button type="submit" disabled={busy} className={options.danger ? dangerButton : primaryButton}>
            {busy ? 'Memproses...' : options.confirmText}
          </button>
        </div>
      </form>
    </Modal>
  );
}
