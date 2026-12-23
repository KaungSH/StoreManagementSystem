import { useState, type FormEvent } from 'react';
import { Lock, Mail, Store, User } from 'lucide-react';
import { authApi } from '../services/authApi';
import type { AuthSession } from '../types/store';

interface AuthPageProps {
  onAuthenticated: (session: AuthSession) => void;
}

export function AuthPage({ onAuthenticated }: AuthPageProps) {
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [fullname, setFullname] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError('');
    setNotice('');

    if (!email.trim() || !password.trim()) {
      setError('Email and password are required.');
      return;
    }

    setLoading(true);
    try {
      if (mode === 'login') {
        const session = await authApi.login({ email: email.trim(), password });
        onAuthenticated(session);
      } else {
        await authApi.register({
          fullname: fullname.trim() || email.trim(),
          email: email.trim(),
          password,
        });
        setNotice('Account created. Switch to Login to sign in.');
        setMode('login');
        setPassword('');
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Authentication failed');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-[#0B1315] p-4 text-[#F1F5F9]">
      <div className="w-full max-w-md rounded-xl border border-[#1E3238] bg-[#111E22] p-6 shadow-xl space-y-5">
        <div className="flex items-center gap-3">
          <div className="flex h-10 w-10 items-center justify-center rounded-lg border border-teal-500/30 bg-teal-500/10 text-teal-400">
            <Store className="h-5 w-5" />
          </div>
          <div>
            <h1 className="text-base font-semibold tracking-tight text-[#F1F5F9]">
              Store Management
            </h1>
            <p className="text-xs text-[#94A3B8]">
              {mode === 'login' ? 'Sign in to your console' : 'Create a new account'}
            </p>
          </div>
        </div>

        <div className="grid grid-cols-2 gap-1.5 rounded-lg border border-[#1E3238] bg-[#0B1315] p-1">
          <button
            type="button"
            onClick={() => {
              setMode('login');
              setError('');
            }}
            className={`rounded-md py-1.5 text-sm font-medium transition cursor-pointer ${
              mode === 'login'
                ? 'bg-teal-500/15 text-teal-300 border border-teal-500/30'
                : 'text-[#94A3B8] border border-transparent hover:text-[#F1F5F9]'
            }`}
          >
            Login
          </button>
          <button
            type="button"
            onClick={() => {
              setMode('register');
              setError('');
            }}
            className={`rounded-md py-1.5 text-sm font-medium transition cursor-pointer ${
              mode === 'register'
                ? 'bg-teal-500/15 text-teal-300 border border-teal-500/30'
                : 'text-[#94A3B8] border border-transparent hover:text-[#F1F5F9]'
            }`}
          >
            Register
          </button>
        </div>

        <form onSubmit={handleSubmit} className="space-y-4">
          {mode === 'register' && (
            <label className="block text-xs font-medium uppercase tracking-wider text-[#94A3B8]">
              Full Name
              <div className="relative mt-1.5">
                <User className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-[#64748B]" />
                <input
                  type="text"
                  value={fullname}
                  onChange={(e) => setFullname(e.target.value)}
                  className="w-full rounded-lg border border-[#1E3238] bg-[#0B1315] pl-9 pr-3 py-2 text-sm text-[#F1F5F9] placeholder-[#64748B] focus:border-teal-500/60 focus:outline-none"
                  placeholder="Alex Rivera"
                />
              </div>
            </label>
          )}

          <label className="block text-xs font-medium uppercase tracking-wider text-[#94A3B8]">
            Email
            <div className="relative mt-1.5">
              <Mail className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-[#64748B]" />
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="w-full rounded-lg border border-[#1E3238] bg-[#0B1315] pl-9 pr-3 py-2 text-sm text-[#F1F5F9] placeholder-[#64748B] focus:border-teal-500/60 focus:outline-none"
                placeholder="manager@store.com"
              />
            </div>
          </label>

          <label className="block text-xs font-medium uppercase tracking-wider text-[#94A3B8]">
            Password
            <div className="relative mt-1.5">
              <Lock className="pointer-events-none absolute left-3 top-2.5 h-4 w-4 text-[#64748B]" />
              <input
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="w-full rounded-lg border border-[#1E3238] bg-[#0B1315] pl-9 pr-3 py-2 text-sm text-[#F1F5F9] placeholder-[#64748B] focus:border-teal-500/60 focus:outline-none"
                placeholder="••••••••"
              />
            </div>
          </label>

          {error && (
            <p className="rounded-lg border border-rose-500/35 bg-rose-500/10 px-3 py-2 text-sm text-rose-300">
              {error}
            </p>
          )}
          {notice && (
            <p className="rounded-lg border border-emerald-500/35 bg-emerald-500/10 px-3 py-2 text-sm text-emerald-300">
              {notice}
            </p>
          )}

          <button
            type="submit"
            disabled={loading}
            className="w-full rounded-lg border border-teal-400/40 bg-teal-500/20 py-2.5 text-sm font-medium text-teal-200 transition hover:bg-teal-500/30 disabled:opacity-50 cursor-pointer"
          >
            {loading ? 'Please wait...' : mode === 'login' ? 'Sign In' : 'Create Account'}
          </button>
        </form>
      </div>
    </div>
  );
}