import type { ReactNode } from 'react';
import type { Role } from '../../types/store';
import { Footer } from './Footer';
import { Header } from './Header';
import { Sidebar, type NavSection } from './Sidebar';

interface AppLayoutProps {
  activeSection: NavSection;
  onSelectSection: (section: NavSection) => void;
  role: Role;
  userEmail?: string;
  storeName?: string;
  onLogout: () => void;
  children: ReactNode;
}

export function AppLayout({
  activeSection,
  onSelectSection,
  role,
  userEmail,
  storeName,
  onLogout,
  children,
}: AppLayoutProps) {
  return (
    <div className="min-h-screen flex flex-col bg-[#0B1315] text-[#F1F5F9] selection:bg-teal-500/30 selection:text-teal-100">
      <Header
        storeName={storeName}
        userEmail={userEmail}
        role={role}
        onLogout={onLogout}
      />

      <div className="flex flex-1 min-h-0">
        <Sidebar
          activeSection={activeSection}
          role={role}
          onSelect={onSelectSection}
        />

        <main className="flex-1 p-6 overflow-y-auto bg-[#0B1315]">
          {children}
        </main>
      </div>

      <Footer />
    </div>
  );
}