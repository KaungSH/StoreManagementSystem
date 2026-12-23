import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import {
  AlertTriangle,
  ArrowDownRight,
  ArrowUpRight,
  Boxes,
  DollarSign,
  Plus,
  RefreshCw,
  Trash2,
  UserPlus,
  Users,
} from 'lucide-react';
import { storeApi } from '../services/storeApi';
import type { EmployeeUser, ItemResponseModel } from '../types/store';

const STORE_ID_KEY = 'store_active_id';

const inputCls =
  'w-full rounded-lg border border-[#1E3238] bg-[#0B1315] px-3 py-2 text-sm text-[#F1F5F9] placeholder-[#64748B] focus:border-teal-500/60 focus:outline-none';
const btnNeutralCls =
  'inline-flex items-center justify-center gap-1.5 rounded-lg border border-[#1E3238] bg-[#16272C] px-3 py-2 text-sm font-medium text-[#F1F5F9] transition hover:border-teal-500/40 hover:bg-[#1C3238] cursor-pointer';
const btnPrimaryCls =
  'inline-flex items-center justify-center gap-1.5 rounded-lg border border-teal-400/40 bg-teal-500/20 px-4 py-2 text-sm font-medium text-teal-200 transition hover:bg-teal-500/30 cursor-pointer';
const btnDangerCls =
  'inline-flex items-center justify-center gap-1.5 rounded-lg border border-rose-500/35 bg-rose-500/10 px-3 py-1.5 text-xs font-medium text-rose-300 transition hover:border-rose-500/60 hover:bg-rose-500/20 cursor-pointer';

export function ManagerDashboard() {
  const [storeId, setStoreId] = useState<string>(() => localStorage.getItem(STORE_ID_KEY) ?? '');
  const [items, setItems] = useState<ItemResponseModel[]>([]);
  const [employees, setEmployees] = useState<EmployeeUser[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [status, setStatus] = useState('');

  // Add item form
  const [itemName, setItemName] = useState('');
  const [itemPrice, setItemPrice] = useState('');
  const [itemQty, setItemQty] = useState('10');

  // Hire employee form
  const [fullname, setFullname] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [salary, setSalary] = useState('500');

  // Per-row adjust quantities
  const [amounts, setAmounts] = useState<Record<string, number>>({});

  const loadData = useCallback(async (targetStoreId: string) => {
    setError('');
    setLoading(true);
    try {
      const empList = await storeApi.listEmployees();
      setEmployees(empList);

      if (targetStoreId.trim()) {
        const itemList = await storeApi.getStoreItems(targetStoreId.trim());
        setItems(itemList);
      } else {
        setItems([]);
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to load dashboard data');
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    localStorage.setItem(STORE_ID_KEY, storeId);
  }, [storeId]);

  useEffect(() => {
    void loadData(storeId);
  }, [loadData, storeId]);

  const stats = useMemo(() => {
    const lowStock = items.filter((i) => i.active && i.quantity <= 5).length;
    const payroll = employees.reduce((sum, e) => sum + (Number(e.salary) || 0), 0);
    return {
      totalItems: items.length,
      lowStock,
      staffCount: employees.length,
      payroll,
    };
  }, [items, employees]);

  async function handleAddItem(e: FormEvent) {
    e.preventDefault();
    setError('');
    setStatus('');

    const price = Number(itemPrice);
    const quantity = Number(itemQty);
    if (!storeId.trim()) return setError('Enter a Store ID before adding items.');
    if (!itemName.trim()) return setError('Item name is required.');
    if (!Number.isFinite(price) || price <= 0) return setError('Price must be greater than 0.');
    if (!Number.isInteger(quantity) || quantity < 0) return setError('Quantity must be 0 or more.');

    try {
      await storeApi.createItem({
        name: itemName.trim(),
        price,
        quantity,
        storeId: storeId.trim(),
      });
      setItemName('');
      setItemPrice('');
      setItemQty('10');
      setStatus('Item added.');
      await loadData(storeId);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not add item');
    }
  }

  async function handleAdjustStock(itemId: string, mode: 'restock' | 'sell') {
    setError('');
    setStatus('');
    const amount = amounts[itemId] ?? 1;
    if (!Number.isInteger(amount) || amount <= 0) {
      setError('Adjustment amount must be at least 1.');
      return;
    }

    try {
      if (mode === 'restock') {
        await storeApi.restockItem(itemId, amount);
        setStatus(`Restocked +${amount}.`);
      } else {
        await storeApi.sellItem(itemId, amount);
        setStatus(`Recorded sale of ${amount}.`);
      }
      await loadData(storeId);
    } catch (err) {
      setError(err instanceof Error ? err.message : `Failed to ${mode} item`);
    }
  }

  async function handleHire(e: FormEvent) {
    e.preventDefault();
    setError('');
    setStatus('');

    const numericSalary = Number(salary);
    if (!fullname.trim() || !email.trim() || !password.trim()) {
      return setError('Name, email, and password are required to hire staff.');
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
        role: 'STAFF',
      });
      setFullname('');
      setEmail('');
      setPassword('');
      setSalary('500');
      setStatus('Employee hired.');
      await loadData(storeId);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to hire employee');
    }
  }

  async function handleFire(userId: string, name: string) {
    setError('');
    setStatus('');
    try {
      await storeApi.fireEmployee(userId);
      setStatus(`Removed ${name}.`);
      await loadData(storeId);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Failed to remove employee');
    }
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-xl font-semibold tracking-tight text-[#F1F5F9]">
            Manager Dashboard
          </h1>
          <p className="text-sm text-[#94A3B8]">
            Manage store inventory, stock movements, and staff.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-2.5">
          <input
            className="w-72 rounded-lg border border-[#1E3238] bg-[#111E22] px-3 py-2 text-sm text-[#F1F5F9] placeholder-[#64748B] focus:border-teal-500/60 focus:outline-none"
            value={storeId}
            onChange={(e) => setStoreId(e.target.value)}
            placeholder="Paste Store UUID to load items"
          />
          <button
            type="button"
            className={btnNeutralCls}
            onClick={() => void loadData(storeId)}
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

      <section className="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <div className="rounded-xl border border-[#1E3238] bg-[#111E22] p-4">
          <div className="flex items-center justify-between text-xs font-medium text-[#94A3B8]">
            <span>Items in Store</span>
            <Boxes className="h-4 w-4 text-teal-400" />
          </div>
          <div className="mt-2 text-2xl font-semibold text-[#F1F5F9]">{stats.totalItems}</div>
        </div>

        <div className="rounded-xl border border-rose-500/25 bg-[#111E22] p-4">
          <div className="flex items-center justify-between text-xs font-medium text-[#94A3B8]">
            <span>Low Stock (&le; 5)</span>
            <AlertTriangle className="h-4 w-4 text-rose-400" />
          </div>
          <div className="mt-2 text-2xl font-semibold text-rose-300">{stats.lowStock}</div>
        </div>

        <div className="rounded-xl border border-[#1E3238] bg-[#111E22] p-4">
          <div className="flex items-center justify-between text-xs font-medium text-[#94A3B8]">
            <span>Employees</span>
            <Users className="h-4 w-4 text-teal-400" />
          </div>
          <div className="mt-2 text-2xl font-semibold text-[#F1F5F9]">{stats.staffCount}</div>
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
        <h2 className="text-base font-semibold text-[#F1F5F9]">Inventory</h2>

        <form className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-4 items-end" onSubmit={handleAddItem}>
          <label className="block text-xs font-medium text-[#94A3B8]">
            Item Name
            <input
              className={`${inputCls} mt-1`}
              value={itemName}
              onChange={(e) => setItemName(e.target.value)}
              placeholder="Coffee Beans"
            />
          </label>
          <label className="block text-xs font-medium text-[#94A3B8]">
            Price
            <input
              className={`${inputCls} mt-1`}
              type="number"
              step="0.01"
              value={itemPrice}
              onChange={(e) => setItemPrice(e.target.value)}
              placeholder="12.50"
            />
          </label>
          <label className="block text-xs font-medium text-[#94A3B8]">
            Initial Qty
            <input
              className={`${inputCls} mt-1`}
              type="number"
              value={itemQty}
              onChange={(e) => setItemQty(e.target.value)}
            />
          </label>
          <button type="submit" className={btnPrimaryCls}>
            <Plus className="h-4 w-4" />
            Add Item
          </button>
        </form>

        <div className="overflow-x-auto rounded-lg border border-[#1E3238]">
          <table className="w-full text-left text-sm">
            <thead className="bg-[#0B1315] text-xs uppercase tracking-wider text-[#64748B]">
              <tr>
                <th className="px-4 py-3">Name</th>
                <th className="px-4 py-3">Price</th>
                <th className="px-4 py-3">Qty</th>
                <th className="px-4 py-3">Status</th>
                <th className="px-4 py-3">Adjust</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#1E3238]">
              {items.length === 0 ? (
                <tr>
                  <td colSpan={5} className="px-4 py-6 text-center text-[#94A3B8]">
                    {storeId.trim()
                      ? 'No items found for this store.'
                      : 'Enter a Store UUID above to view items.'}
                  </td>
                </tr>
              ) : (
                items.map((item) => {
                  const isLow = item.active && item.quantity <= 5;
                  return (
                    <tr key={item.itemId} className="hover:bg-[#16272C]/60">
                      <td className="px-4 py-3 font-medium text-[#F1F5F9]">{item.name}</td>
                      <td className="px-4 py-3 font-mono text-[#94A3B8]">
                        {Number(item.price).toFixed(2)}
                      </td>
                      <td className="px-4 py-3">
                        <span
                          className={`inline-flex items-center gap-1 rounded-full px-2 py-0.5 text-xs font-medium ${
                            isLow
                              ? 'border border-rose-500/35 bg-rose-500/15 text-rose-300'
                              : 'bg-[#16272C] text-[#F1F5F9]'
                          }`}
                        >
                          {item.quantity}
                        </span>
                      </td>
                      <td className="px-4 py-3">
                        <span
                          className={`rounded-md px-2 py-0.5 text-xs font-medium ${
                            item.active
                              ? 'border border-teal-500/30 bg-teal-500/10 text-teal-300'
                              : 'bg-[#1E3238] text-[#94A3B8]'
                          }`}
                        >
                          {item.active ? 'Active' : 'Inactive'}
                        </span>
                      </td>
                      <td className="px-4 py-3">
                        <div className="flex items-center gap-2">
                          <input
                            type="number"
                            min={1}
                            className="w-16 rounded-md border border-[#1E3238] bg-[#0B1315] px-2 py-1 text-sm text-[#F1F5F9]"
                            value={amounts[item.itemId] ?? 1}
                            onChange={(e) =>
                              setAmounts((prev) => ({
                                ...prev,
                                [item.itemId]: Number(e.target.value),
                              }))
                            }
                          />
                          <button
                            type="button"
                            className={btnNeutralCls}
                            onClick={() => void handleAdjustStock(item.itemId, 'restock')}
                          >
                            <ArrowUpRight className="h-3.5 w-3.5 text-teal-400" />
                            Restock
                          </button>
                          <button
                            type="button"
                            className={btnNeutralCls}
                            onClick={() => void handleAdjustStock(item.itemId, 'sell')}
                          >
                            <ArrowDownRight className="h-3.5 w-3.5 text-rose-400" />
                            Sell
                          </button>
                        </div>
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
        <h2 className="text-base font-semibold text-[#F1F5F9]">Employees</h2>

        <form
          className="grid grid-cols-1 gap-3 sm:grid-cols-2 lg:grid-cols-5 items-end"
          onSubmit={handleHire}
        >
          <label className="block text-xs font-medium text-[#94A3B8]">
            Full Name
            <input
              className={`${inputCls} mt-1`}
              value={fullname}
              onChange={(e) => setFullname(e.target.value)}
              placeholder="Sam Lee"
            />
          </label>
          <label className="block text-xs font-medium text-[#94A3B8]">
            Email
            <input
              className={`${inputCls} mt-1`}
              type="email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              placeholder="staff@store.com"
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
            Hire Staff
          </button>
        </form>

        <div className="overflow-x-auto rounded-lg border border-[#1E3238]">
          <table className="w-full text-left text-sm">
            <thead className="bg-[#0B1315] text-xs uppercase tracking-wider text-[#64748B]">
              <tr>
                <th className="px-4 py-3">Name</th>
                <th className="px-4 py-3">Email</th>
                <th className="px-4 py-3">Salary</th>
                <th className="px-4 py-3">Action</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-[#1E3238]">
              {employees.length === 0 ? (
                <tr>
                  <td colSpan={4} className="px-4 py-6 text-center text-[#94A3B8]">
                    No employees listed yet.
                  </td>
                </tr>
              ) : (
                employees.map((emp) => (
                  <tr key={emp.userId} className="hover:bg-[#16272C]/60">
                    <td className="px-4 py-3 font-medium text-[#F1F5F9]">{emp.fullname}</td>
                    <td className="px-4 py-3 text-[#94A3B8]">{emp.email}</td>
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
                        Fire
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