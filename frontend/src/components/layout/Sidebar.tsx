import { Boxes, LayoutDashboard, Users } from 'lucide-react';
import type { Role } from '../../types/store';

export type NavSection = 'dashboard' | 'inventory' | 'employees';

interface SidebarProps {
  activeSection: NavSection;
  role: Role;
  onSelect: (section: NavSection) => void;
}

export function Sidebar({ activeSection, role, onSelect }: SidebarProps) {
  const canManageEmployees = role === 'MANAGER' || role === 'OWNER';

  const navItemClass = (section: NavSection) =>
    `w-full flex items-center gap-2.5 text-left px-3 py-2.5 rounded-lg text-sm font-medium transition cursor-pointer ${
      activeSection === section
        ? 'bg-teal-500/15 text-teal-300 border border-teal-500/30 shadow-sm'
        : 'text-[#94A3B8] border border-transparent hover:bg-[#16272C] hover:text-[#F1F5F9]'
    }`;

  return (
    <aside className="w-60 shrink-0 border-r border-[#1E3238] bg-[#111E22] p-4 flex flex-col gap-1.5">
      <div className="px-3 py-2 text-[11px] font-semibold uppercase tracking-wider text-[#64748B]">
        Store Console
      </div>

      <button
        type="button"
        className={navItemClass('dashboard')}
        onClick={() => onSelect('dashboard')}
      >
        <LayoutDashboard className="h-4 w-4 shrink-0" />
        <span>Dashboard</span>
      </button>

      <button
        type="button"
        className={navItemClass('inventory')}
        onClick={() => onSelect('inventory')}
      >
        <Boxes className="h-4 w-4 shrink-0" />
        <span>Inventory</span>
      </button>

      {canManageEmployees && (
        <button
          type="button"
          className={navItemClass('employees')}
          onClick={() => onSelect('employees')}
        >
          <Users className="h-4 w-4 shrink-0" />
          <span>Employees</span>
        </button>
      )}
    </aside>
  );
}