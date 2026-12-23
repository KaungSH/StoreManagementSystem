import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import {
  Building2,
  DollarSign,
  Plus,
  RefreshCw,
  ShieldCheck,
  Store,
  Trash2,
  UserCheck,
  UserPlus,
  Users,
} from 'lucide-react';
import { storeApi } from '../services/storeApi';
import type { EmployeeUser, StoreResponse } from '../types/store';

const STORE_ID_KEY = 'store_active_id';

const inputCls =
  'w-full rounded-lg border border-[#1E3238] bg-[#0B1315] px-3 py-2 text-sm text-[#F1F5F9] placeholder-[#64748B] focus:border-teal-500/60 focus:outline-none';
const btnNeutralCls =
  'inline-flex items-center justify-center gap-1.5 rounded-lg border border-[#1E3238] bg-[#16272C] px-3 py-2 text-sm font-medium text-[#F1F5F9] transition hover:border-teal-500/40 hover:bg-[#1C3238] cursor-pointer';
const btnPrimaryCls =
  'inline-flex items-center justify-center gap-1.5 rounded-lg border border-teal-400/40 bg-teal-500/20 px-4 py-2 text-sm font-medium text-teal-200 transition hover:bg-teal-500/30 cursor-pointer';
const btnDangerCls =
  'inline-flex items-center justify-center gap-1.5 rounded-lg border border-rose-500/35 bg-rose-500/10 px-3 py-1.5 text-xs font-medium text-rose-300 transition hover:border-rose-500/60 hover:bg-rose-500/20 cursor-pointer';

export function OwnerDashboard() {
  const [stores, setStores] = useState<StoreResponse[]>([]);
  const [selectedStoreId, setSelectedStoreId] = useState<string>(
    () => localStorage.getItem(STORE_ID_KEY) ?? ''
  );
  const [storeName, setStoreName] = useState('');
  const [storeLocation, setStoreLocation] = useState('');
  const [storeBudget, setStoreBudget] = useState('0');
  const [managerId, setManagerId] = useState('');

  const [employees, setEmployees] = useState<EmployeeUser[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [status, setStatus] = useState('');

  const [fullname, setFullname] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [salary, setSalary] = useState('1800');

  const safeEmployees = useMemo(
    () => (Array.isArray(employees) ? employees : []),
    [employees]
  );

  const safeStores = useMemo(
    () => (Array.isArray(stores) ? stores : []),
    [stores]
  );

  const managers = useMemo(
    () => safeEmployees.filter((e) => e.role === 'MANAGER'),
    [safeEmployees]
  );

  const managerNameById = useMemo(() => {
    const map = new Map<string, string>();
    for (const emp of safeEmployees) {
      map.set(emp.userId, emp.fullname);
    }
    return map;
  }, [safeEmployees]);

  const loadStores = useCallback(async (): Promise<string | null> => {
    try {
      const data = await storeApi.listStores();
      const list = Array.isArray(data) ? data : [];
      setStores(list);
      return list[0]?.storeId ?? null;
    } catch (err) {
      setStores([]);
      setError((prev) =>
        prev || (err instanceof Error ? err.message : 'Failed to load stores')
      );
      return null;
    }
  }, []);

  const loadEmployees = useCallback(async () => {
    try {
      const data = await storeApi.listEmployees();
      const list = Array.isArray(data) ? data : [];
      setEmployees(list);
    } catch (err) {
      setEmployees([]);
      setError((prev) =>
        prev || (err instanceof Error ? err.message : 'Failed to load employees')
      );
    }
  }, []);

  const refreshAll = useCallback(async () => {
    setError('');
    setLoading(true);
    try {
      const [firstStoreId] = await Promise.all([loadStores(), loadEmployees()]);
      setSelectedStoreId((prev) => prev || firstStoreId || '');
    } finally {
      setLoading(false);
    }
  }, [loadStores, loadEmployees]);

  useEffect(() => {
    void refreshAll();
  }, [refreshAll]);

  useEffect(() => {
    if (!managerId && managers[0]?.userId) {
      setManagerId(managers[0].userId);
    }
  }, [managers, managerId]);

  useEffect(() => {
    if (selectedStoreId) {
      localStorage.setItem(STORE_ID_KEY, selectedStoreId);
    } else {
      localStorage.removeItem(STORE_ID_KEY);
    }
  }, [selectedStoreId]);

  const stats = useMemo(() => {
    const managersCount = safeEmployees.filter((e) => e.role === 'MANAGER').length;
    const staffCount = safeEmployees.filter((e) => e.role === 'STAFF').length;
    const payroll = safeEmployees.reduce((sum, e) => sum + (Number(e.salary) || 0), 0);
    return { total: safeEmployees.length, managers: managersCount, staff: staffCount, payroll };
  }, [safeEmployees]);

  async function handleCreateStore(e: FormEvent) {
    e.preventDefault();
    setError('');
    setStatus('');

    if (!storeName.trim()) return setError('Store name is required.');
    if (!storeLocation.trim()) return setError('Store location is required.');
    if (!managerId) return setError('Select a manager before creating a store.');

    const numericBudget = Number(storeBudget);
    if (!Number.isFinite(numericBudget) || numericBudget < 0) {
      return setError('Budget must be 0 or more.');
    }

    try {
      const created = await storeApi.createStore({
        name: storeName.trim(),
        location: storeLocation.trim(),
        budget: numericBudget,
        managerId,
      });
      setStoreName('');
      setStoreLocation('');
      setStoreBudget('0');
      setSelectedStoreId(created.storeId);
      localStorage.setItem(STORE_ID_KEY, created.storeId);
      setStatus(`Created store "${created.name}".`);
      await loadStores();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to create store');
    }
  }

  async function handleHireManager(e: FormEvent) {
    e.preventDefault();
    setError('');
    setStatus('');

    const numericSalary = Number(salary);
    if (!fullname.trim() || !email.trim() || !password.trim()) {
      return setError('Full name, email, and password are required.');
    }
    if (!Number.isFinite(numericSalary) || numericSalary < 0) {
      return setError('Salary must be 0 or more.');
    }

    try {
      await storeApi.hireEmployee({
        userId: '',
        fullname: fullname.trim(),
        email: email.trim(),
        password,
        salary: numericSalary,
        role: 'MANAGER',
      });
      setFullname('');
      setEmail('');
      setPassword('');
      setSalary('1800');
      setStatus('Manager hired.');
      await loadEmployees();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to hire manager');
    }
  }

  async function handleFire(userId: string, name: string) {
    setError('');
    setStatus('');
    try {
      await storeApi.fireEmployee(userId);
      setStatus(`Removed ${name}.`);
      await loadEmployees();
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to remove employee');
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-xl font-semibold tracking-tight text-[#F1F5F9]">
            Owner Dashboard
          </h1>
          <p className="text-sm text-[#94A3B8]">
            Create stores, hire managers, and view manager &amp; staff accounts.
          </p>
        </div>
        <div className="flex flex-wrap items-center gap-2.5">
          {safeStores.length > 0 && (
            <select
              value={selectedStoreId}
              onChange={(e) => setSelectedStoreId(e.target.value)}
              className="rounded-lg border border-[#1E3238] bg-[#111E22] px-3 py-2 text-sm text-[#F1F5F9] focus:border-teal-500/60 focus:outline-none"
              aria-label="Active store"
            >
              {safeStores.map((store) => (
                <option key={store.storeId} value={store.storeId}>
                  {store.name}
                </option>
              ))}
            </select>
          )}
          <button
            type="button"
            className={btnNeutralCls}
            onClick={() => void refreshAll()}
          >
            <RefreshCw className={`h-4 w-4 ${loading ? 'animate-spin text-teal-400' : ''}`} />
            {loading ? 'Loading...' : 'Refresh'}
          </button>
        </div>
      </div>

      {error && (
        <div className="rounded-lg border border-rose-500/35 bg-rose-500/10 px-4 py-2.5 text-sm text-rose-300">
          {error}
        </div>
      )}
      {status && (
        <div className="rounded-lg border border-emerald-500/35 bg-emerald-500/10 px-4 py-2.5 text-sm text-emerald-300">
          {status}
        </div>
      )}

      <section className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-5">
        <div className="rounded-xl border border-[#1E3238] bg-[#111E22] p-4">
          <div className="flex items-center justify-between text-xs font-medium text-[#94A3B8]">
            <span>Stores</span>
            <Store className="h-4 w-4 text-teal-400" />
          </div>
          <div className="mt-2 text-2xl font-semibold text-[#F1F5F9]">{safeStores.length}</div>
        </div>

        <div className="rounded-xl border border-[#1E3238] bg-[#111E22] p-4">
          <div className="flex items-center justify-between text-xs font-medium text-[#94A3B8]">
            <span>Total Accounts</span>
            <Users className="h-4 w-4 text-teal-400" />
          </div>
          <div className="mt-2 text-2xl font-semibold text-[#F1F5F9]">{stats.total}</div>
        </div>

        <div className="rounded-xl border border-[#1E3238] bg-[#111E22] p-4">
          <div className="flex items-center justify-between text-xs font-medium text-[#94A3B8]">
            <span>Managers</span>
            <ShieldCheck className="h-4 w-4 text-teal-400" />
          </div>
          <div className="mt-2 text-2xl font-semibold text-teal-300">{stats.managers}</div>
        </div>

        <div className="rounded-xl border border-[#1E3238] bg-[#111E22] p-4">
          <div className="flex items-center justify-between text-xs font-medium text-[#94A3B8]">
            <span>Staff</span>
            <UserCheck className="h-4 w-4 text-[#94A3B8]" />
          </div>
          <div className="mt-2 text-2xl font-semibold text-[#F1F5F9]">{stats.staff}</div>
        </div>

        <div className="rounded-xl border border-[#1E3238] bg-[#111E22] p-4">
          <div className="flex items-center justify-between text-xs font-medium text-[#94A3B8]">
            <span>Total Payroll</span>
            <DollarSign className="h-4 w-4 text-teal-400" />
          </div>
          <div className="mt-2 text-2xl font-semibold text-[#F1F5F9]">
            {stats.payroll.toFixed(2)}
          </div>
        </div>
      </section>

      <section className="rounded-xl border border-[#1E3238] bg-[#111E22] p-5 space-y-4">
        <div className="flex items-center gap-2">
          <Building2 className="h-4 w-4 text-teal-400" />
          <h2 className="text-base font-semibold text-[#F1F5F9]">Stores</h2>
        </div>

        <form
          className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-5 items-end"
          onSubmit={handleCreateStore}
        >
          <label className="block text-xs font-medium text-[#94A3B8]">
            Store Name
            <input
              className={`${inputCls} mt-1`}
              value={storeName}
              onChange={(e) => setStoreName(e.target.value)}
              placeholder="Downtown Flagship"
            />
          </label>
          <label className="block text-xs font-medium text-[#94A3B8]">
            Location
            <input
              className={`${inputCls} mt-1`}
              value={storeLocation}
              onChange={(e) => setStoreLocation(e.target.value)}
              placeholder="123 Main St"
            />
          </label>
          <label className="block text-xs font-medium text-[#94A3B8]">
            Budget
            <input
              className={`${inputCls} mt-1`}
              type="number"
              step="0.01"
              value={storeBudget}
              onChange={(e) => setStoreBudget(e.target.value)}
            />
          </label>
          <label className="block text-xs font-medium text-[#94A3B8]">
            Manager
            <select
              className={`${inputCls} mt-1`}
              value={managerId}
              onChange={(e) => setManagerId(e.target.value)}
            >
              <option value="">Select manager...</option>
              {managers.map((m) => (
                <option key={m.userId} value={m.userId}>
                  {m.fullname} ({m.email})
                </option>
              ))}
            </select>
          </label>
          <button type="submit" className={btnPrimaryCls}>
            <Plus className="h-4 w-4" />
            Create Store
          </button>
        </form>

        <div className="overflow-x-auto rounded-lg border border-[#1E3238]">
          <table className="w-full text-left text-sm">
            <thead className="bg-[#0B1315] text-xs uppercase tracking-wider text-[#64748B]">
              <tr>
                <th className="px-4 py-3">Name</th>
                <th className="px-4 py-3">Location</th>
                <th className="px-4 py-3">Budget</th>
                <th className="px-4 py-3">Manager</th>
                <th className="px-4 py-3">Store ID</th>
                <th className="px-4 py-3">Active</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#1E3238]">
              {safeStores.length === 0 ? (
                <tr>
                  <td colSpan={6} className="px-4 py-6 text-center text-[#94A3B8]">
                    No stores created yet.
                  </td>
                </tr>
              ) : (
                safeStores.map((store) => {
                  const isSelected = store.storeId === selectedStoreId;
                  const managerLabel =
                    managerNameById.get(store.managerId) ?? store.managerId ?? '—';
                  return (
                    <tr key={store.storeId} className="hover:bg-[#16272C]/60">
                      <td className="px-4 py-3 font-medium text-[#F1F5F9]">{store.name}</td>
                      <td className="px-4 py-3 text-[#94A3B8]">{store.location || '—'}</td>
                      <td className="px-4 py-3 font-mono text-[#94A3B8]">
                        {Number(store.budget ?? 0).toFixed(2)}
                      </td>
                      <td className="px-4 py-3 text-[#94A3B8]">{managerLabel}</td>
                      <td className="px-4 py-3 font-mono text-xs text-[#94A3B8]">
                        {store.storeId}
                      </td>
                      <td className="px-4 py-3">
                        <button
                          type="button"
                          onClick={() => setSelectedStoreId(store.storeId)}
                          className={`rounded-md px-2.5 py-1 text-xs font-medium transition cursor-pointer ${
                            isSelected
                              ? 'border border-teal-500/35 bg-teal-500/15 text-teal-300'
                              : 'border border-[#1E3238] bg-[#16272C] text-[#94A3B8] hover:text-[#F1F5F9]'
                          }`}
                        >
                          {isSelected ? 'Selected' : 'Use Store'}
                        </button>
                      </td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>
      </section>

      <section className="rounded-xl border border-[#1E3238] bg-[#111E22] p-5 space-y-4">
        <h2 className="text-base font-semibold text-[#F1F5F9]">Hire Manager</h2>
        <form
          className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-5 items-end"
          onSubmit={handleHireManager}
        >
          <label className="block text-xs font-medium text-[#94A3B8]">
            Full Name
            <input
              className={`${inputCls} mt-1`}
              value={fullname}
              onChange={(e) => setFullname(e.target.value)}
              placeholder="Alex Rivera"
            />
          </label>
          <label className="block text-xs font-medium text-[#94A3B8]">
            Email (Login)
            <input
              className={`${inputCls} mt-1`}
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="manager@store.com"
            />
          </label>
          <label className="block text-xs font-medium text-[#94A3B8]">
            Password
            <input
              className={`${inputCls} mt-1`}
              type="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              placeholder="••••••••"
            />
          </label>
          <label className="block text-xs font-medium text-[#94A3B8]">
            Salary
            <input
              className={`${inputCls} mt-1`}
              type="number"
              step="0.01"
              value={salary}
              onChange={(e) => setSalary(e.target.value)}
            />
          </label>
          <button type="submit" className={btnPrimaryCls}>
            <UserPlus className="h-4 w-4" />
            Hire Manager
          </button>
        </form>
      </section>

      <section className="rounded-xl border border-[#1E3238] bg-[#111E22] p-5 space-y-4">
        <h2 className="text-base font-semibold text-[#F1F5F9]">Managers &amp; Staff</h2>
        <div className="overflow-x-auto rounded-lg border border-[#1E3238]">
          <table className="w-full text-left text-sm">
            <thead className="bg-[#0B1315] text-xs uppercase tracking-wider text-[#64748B]">
              <tr>
                <th className="px-4 py-3">Name</th>
                <th className="px-4 py-3">Email</th>
                <th className="px-4 py-3">Role</th>
                <th className="px-4 py-3">Salary</th>
                <th className="px-4 py-3">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#1E3238]">
              {safeEmployees.length === 0 ? (
                <tr>
                  <td colSpan={5} className="px-4 py-6 text-center text-[#94A3B8]">
                    No employees listed yet.
                  </td>
                </tr>
              ) : (
                safeEmployees.map((emp) => (
                  <tr key={emp.userId} className="hover:bg-[#16272C]/60">
                    <td className="px-4 py-3 font-medium text-[#F1F5F9]">{emp.fullname}</td>
                    <td className="px-4 py-3 text-[#94A3B8]">{emp.email}</td>
                    <td className="px-4 py-3">
                      <span
                        className={`inline-block rounded-full px-2.5 py-0.5 text-xs font-semibold ${
                          emp.role === 'MANAGER'
                            ? 'border border-teal-500/35 bg-teal-500/15 text-teal-300'
                            : 'border border-[#1E3238] bg-[#16272C] text-[#94A3B8]'
                        }`}
                      >
                        {emp.role}
                      </span>
                    </td>
                    <td className="px-4 py-3 font-mono text-[#94A3B8]">
                      {Number(emp.salary).toFixed(2)}
                    </td>
                    <td className="px-4 py-3">
                      <button
                        type="button"
                        className={btnDangerCls}
                        onClick={() => void handleFire(emp.userId, emp.fullname)}
                      >
                        <Trash2 className="h-3.5 w-3.5" />
                        Remove
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
