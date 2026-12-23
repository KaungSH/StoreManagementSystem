import { useEffect, useState } from 'react';
import { Boxes, ShieldCheck, Users } from 'lucide-react';
import { AppLayout } from './components/layout/AppLayout';
import type { NavSection } from './components/layout/Sidebar';
import { AuthPage } from './page/AuthPage';
import { setAuthToken } from './services/storeApi';
import type { AuthSession } from './types/store';
import { ManagerDashboard } from './page/ManagerDashboard';
import { OwnerDashboard } from './page/OwnerDashboard';

const SESSION_KEY = 'store_session';

export default function App() {
  const [session, setSession] = useState<AuthSession | null>(() => {
    const saved = localStorage.getItem(SESSION_KEY);
    return saved ? (JSON.parse(saved) as AuthSession) : null;
  });
  const [activeSection, setActiveSection] = useState<NavSection>('dashboard');

  useEffect(() => {
    setAuthToken(session?.token ?? null);
    if (session) {
      localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    } else {
      localStorage.removeItem(SESSION_KEY);
    }
  }, [session]);

  const handleLogout = () => {
    setSession(null);
    setActiveSection('dashboard');
  };

  if (!session) {
    return <AuthPage onAuthenticated={setSession} />;
  }

  const sectionIcon =
    activeSection === 'inventory' ? (
      <Boxes className="h-5 w-5 text-teal-400" />
    ) : activeSection === 'employees' ? (
      <Users className="h-5 w-5 text-teal-400" />
    ) : (
      <ShieldCheck className="h-5 w-5 text-teal-400" />
    );

  return (
    <AppLayout
      activeSection={activeSection}
      onSelectSection={setActiveSection}
      role={session.role}
      userEmail={session.email}
      onLogout={handleLogout}
    >
      {activeSection === 'dashboard' ? (
        session.role === 'OWNER' ? (
          <OwnerDashboard />
        ) : (
          <ManagerDashboard />
        )
      ) : (
        <div className="rounded-xl border border-[#1E3238] bg-[#111E22] p-6 space-y-2">
          <div className="flex items-center gap-2.5">
            {sectionIcon}
            <h1 className="text-xl font-semibold capitalize text-[#F1F5F9]">
              {activeSection}
            </h1>
          </div>
          <p className="text-sm text-[#94A3B8]">
            Signed in as <strong className="text-[#F1F5F9]">{session.email}</strong>{' '}
            <span className="ml-1 rounded-md border border-teal-500/30 bg-teal-500/10 px-2 py-0.5 text-xs font-medium text-teal-300">
              {session.role}
            </span>
          </p>
        </div>
      )}
    </AppLayout>
  );
}