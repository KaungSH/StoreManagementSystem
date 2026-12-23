import { Server } from 'lucide-react';

export function Footer() {
  return (
    <footer className="border-t border-[#1E3238] bg-[#111E22] px-6 py-3 text-xs text-[#64748B] flex items-center justify-between">
      <span>Store Management System</span>
      <span className="inline-flex items-center gap-1.5 font-mono text-[#94A3B8]">
        <Server className="h-3.5 w-3.5 text-teal-400/80" />
        API: {import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080'}
      </span>
    </footer>
  );
}