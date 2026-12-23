import { LogOut, Store } from 'lucide-react';
import type { Role } from '../../types/store';

interface HeaderProps {
  storeName?: string;
  userEmail?: string;
  role: Role;
  onLogout: () => void;
}

export function Header({
  storeName = 'Store Management',
  userEmail,
  role,
  onLogout,
}: HeaderProps) {
  return (
    <header className="h-14 border-b border-[#1E3238] bg-[#111E22] px-6 flex items-center justify-between">
      <div className="flex items-center gap-3">
        <div className="flex h-8 w-8 items-center justify-center rounded-lg border border-teal-500/30 bg-teal-500/10 text-teal-400">
          <Store className="h-4 w-4" />
        </div>
        <span className="font-semibold tracking-tight text-[#F1F5F9]">
          {storeName}
        </span>
        <span className="rounded-md border border-teal-500/25 bg-[#16272C] px-2 py-0.5 text-xs font-medium text-teal-300">
          {role}
        </span>
      </div>

      <div className="flex items-center gap-4 text-sm">
        {userEmail && (
          <span className="hidden sm:inline text-[#94A3B8]">{userEmail}</span>
        )}
        <button
          type="button"
          onClick={onLogout}
          className="inline-flex items-center gap-1.5 rounded-md border border-rose-500/35 bg-rose-500/10 px-3 py-1.5 text-xs font-medium text-rose-300 transition hover:border-rose-500/60 hover:bg-rose-500/20 hover:text-rose-200 cursor-pointer"
        >
          <LogOut className="h-3.5 w-3.5" />
          Logout
        </button>
      </div>
    </header>
  );
}