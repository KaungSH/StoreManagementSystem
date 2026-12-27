import { useCallback, useEffect, useState } from "react";
import { toast } from "react-toastify";
import { isAxiosError } from "axios";
import userService from "../../services/userService";
import { API_ORIGIN } from "../../services/api";
import type { PendingUser, StaffRole } from "../../types/user";

const DEFAULT_AVATAR = "/default-profile.svg";
function avatar(path: string | null) {
  if (!path) return DEFAULT_AVATAR;
  if (/^https?:\/\//i.test(path)) return path;
  return `${API_ORIGIN}${path.startsWith("/") ? path : `/${path}`}`;
}
type EditKind = "role" | "pay";
type EditTarget = { employee: PendingUser; kind: EditKind } | null;

export default function EmployeeManagement() {
  const [employees, setEmployees] = useState<PendingUser[]>([]);
  const [firedEmployees, setFiredEmployees] = useState<PendingUser[]>([]);
  const [rehiringId, setRehiringId] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);
  const [target, setTarget] = useState<EditTarget>(null);
  const [recordEmployee, setRecordEmployee] = useState<PendingUser | null>(null);
  const [recordAmount, setRecordAmount] = useState("");
  const [role, setRole] = useState<StaffRole>("STAFF");
  const [salary, setSalary] = useState("");
  const [saving, setSaving] = useState(false);
  const [firingId, setFiringId] = useState<string | null>(null);

  const load = useCallback(async () => {
    try { const [active, fired] = await Promise.all([userService.getEmployees(), userService.getFiredEmployees()]); setEmployees(active); setFiredEmployees(fired); }
    catch (error) {
      const message = isAxiosError(error) && error.response?.status === 403 ? "Only the owner can manage employees." : "Unable to load employees.";
      toast.error(message);
    } finally { setLoading(false); }
  }, []);
  useEffect(() => { void load(); }, [load]);

  const openEditor = (employee: PendingUser, kind: EditKind) => {
    setTarget({ employee, kind });
    setRole(employee.role === "MANAGER" ? "MANAGER" : "STAFF");
    setSalary(String(employee.salary ?? ""));
  };

  const openSalaryRecord = (employee: PendingUser) => {
    setRecordEmployee(employee);
    setRecordAmount(String(employee.salary ?? ""));
  };

  const save = async () => {
    if (!target) return;
    try {
      setSaving(true);
      if (target.kind === "role") {
        await userService.updateEmployeeRole(target.employee.userId, role);
        setEmployees(current => current.map(item => item.userId === target.employee.userId ? { ...item, role } : item));
        toast.success("Employee role updated.");
      } else {
        const value = Number(salary);
        if (!salary.trim() || !Number.isFinite(value) || value < 0) { toast.error("Enter a valid non-negative default pay."); return; }
        await userService.updateEmployeePay(target.employee.userId, value);
        setEmployees(current => current.map(item => item.userId === target.employee.userId ? { ...item, salary: value } : item));
        if (recordEmployee?.userId === target.employee.userId) setRecordEmployee({ ...recordEmployee, salary: value });
        setRecordAmount(String(value));
        toast.success("Default pay updated.");
      }
      setTarget(null);
    } catch (error) {
      const data = isAxiosError(error) ? error.response?.data : null;
      toast.error(typeof data === "string" ? data : "Unable to save this change.");
    } finally { setSaving(false); }
  };

  const createRecord = async () => {
    if (!recordEmployee) return;
    const amount = Number(recordAmount);
    if (!recordAmount.trim() || !Number.isFinite(amount) || amount <= 0) { toast.error("Enter an amount greater than zero."); return; }
    try {
      setSaving(true);
      await userService.createSalaryRecord(recordEmployee.userId, amount);
      toast.success(`Salary record created for ${recordEmployee.fullname}.`);
      setRecordEmployee(null);
    } catch (error) {
      const data = isAxiosError(error) ? error.response?.data : null;
      toast.error(typeof data === "string" ? data : "Unable to create salary record.");
    } finally { setSaving(false); }
  };

  const rehire = async (employee: PendingUser) => {
    try {
      setRehiringId(employee.userId);
      await userService.rehireEmployee(employee.userId);
      setFiredEmployees(current => current.filter(item => item.userId !== employee.userId));
      setEmployees(current => [...current, { ...employee, isActive: true, isFired: false }]);
      toast.success(`${employee.fullname} has been rehired.`);
    } catch (error) {
      const data = isAxiosError(error) ? error.response?.data : null;
      toast.error(typeof data === "string" ? data : "Unable to rehire this employee.");
    } finally { setRehiringId(null); }
  };

  const fire = async (employee: PendingUser) => {
    if (!window.confirm(`Fire ${employee.fullname}? Their account will be disabled and moved out of pending registrations.`)) return;
    try {
      setFiringId(employee.userId);
      await userService.fireEmployee(employee.userId);
      setEmployees(current => current.filter(item => item.userId !== employee.userId));
      setFiredEmployees(current => [...current, { ...employee, isActive: false, isFired: true }]);
      toast.success(`${employee.fullname} has been marked as fired.`);
    } catch { toast.error("Unable to fire this employee."); }
    finally { setFiringId(null); }
  };

  if (loading) return <div className="page-loading">Loading employees...</div>;
  return <section>
    <div className="page-heading"><div><h1 className="page-title">Employee management</h1><p className="page-subtitle">Manage active staff and managers, default pay, issued salary records, and employment status.</p></div><span className="employee-count">{employees.length} active employees</span></div>
    {employees.length === 0 ? <div className="empty-state"><i className="bi bi-people" /><h2>No active employees</h2><p>Activated staff and managers will appear here.</p></div> :
      <div className="card employee-table-card"><div className="table-responsive"><table className="table align-middle mb-0"><thead><tr><th>Employee</th><th>Role</th><th>Default monthly pay</th><th className="text-end">Actions</th></tr></thead><tbody>
        {employees.map(employee => <tr key={employee.userId}><td><div className="d-flex align-items-center gap-3"><img className="employee-avatar" src={avatar(employee.profileImgPath)} alt="" onError={event => { event.currentTarget.src = DEFAULT_AVATAR; }} /><div><div className="employee-name">{employee.fullname}</div><p className="employee-email">{employee.email}</p></div></div></td><td><span className={`role-pill ${employee.role === "MANAGER" ? "manager" : "staff"}`}>{employee.role}</span></td><td className="salary-cell">{Number(employee.salary ?? 0).toLocaleString()}</td><td><div className="d-flex justify-content-end flex-wrap gap-2"><button className="btn btn-sm btn-outline-primary" onClick={() => openEditor(employee, "role")}><i className="bi bi-person-gear me-1" />Role</button><button className="btn btn-sm btn-primary" onClick={() => openSalaryRecord(employee)}><i className="bi bi-cash-coin me-1" />Pay</button><button className="btn btn-sm btn-outline-danger" disabled={firingId !== null} onClick={() => void fire(employee)}>{firingId === employee.userId ? "Firing..." : <><i className="bi bi-person-x me-1" />Fire</>}</button></div></td></tr>)}
      </tbody></table></div></div>}

    <div className="mt-5">
      <div className="page-heading mb-3"><div><h2 className="h4 mb-1">Fired employees</h2><p className="page-subtitle mb-0">Employees who have been fired. Rehiring restores their active employee status.</p></div><span className="employee-count">{firedEmployees.length} fired</span></div>
      {firedEmployees.length === 0 ? <div className="empty-state"><i className="bi bi-person-check"/><h2>No fired employees</h2><p>Fired employees will appear here.</p></div> : <div className="card employee-table-card"><div className="table-responsive"><table className="table align-middle mb-0"><thead><tr><th>Employee</th><th>Role</th><th className="text-end">Action</th></tr></thead><tbody>{firedEmployees.map(employee => <tr key={employee.userId}><td><div className="d-flex align-items-center gap-3"><img className="employee-avatar" src={avatar(employee.profileImgPath)} alt="" onError={event => { event.currentTarget.src = DEFAULT_AVATAR; }}/><div><div className="employee-name">{employee.fullname}</div><p className="employee-email">{employee.email}</p></div></div></td><td><span className={`role-pill ${employee.role === "MANAGER" ? "manager" : "staff"}`}>{employee.role}</span></td><td><div className="d-flex justify-content-end"><button className="btn btn-sm btn-success" disabled={rehiringId !== null} onClick={() => void rehire(employee)}>{rehiringId === employee.userId ? "Rehiring..." : <><i className="bi bi-person-check me-1"/>Rehire</>}</button></div></td></tr>)}</tbody></table></div></div>}
    </div>

    {recordEmployee && <div className="modal-backdrop-custom" role="presentation" onMouseDown={event => { if (event.target === event.currentTarget && !saving && !target) setRecordEmployee(null); }}><section className="edit-modal" role="dialog" aria-modal="true" aria-labelledby="salary-record-create-title"><div className="d-flex justify-content-between align-items-start mb-3"><div><h2 id="salary-record-create-title">Create salary record</h2><p>{recordEmployee.fullname} · {recordEmployee.email}</p></div><button className="modal-close" aria-label="Close" onClick={() => setRecordEmployee(null)} disabled={saving}><i className="bi bi-x-lg" /></button></div><label className="form-label" htmlFor="record-amount">Salary amount</label><input id="record-amount" className="form-control" type="number" min="0.01" step="0.01" value={recordAmount} onChange={event => setRecordAmount(event.target.value)} placeholder="Enter issued amount"/><div className="salary-record-default-row"><div><span>Current default pay</span><strong>{Number(recordEmployee.salary ?? 0).toLocaleString()}</strong></div><button className="btn btn-sm btn-outline-primary" onClick={() => openEditor(recordEmployee, "pay")} disabled={saving}><i className="bi bi-pencil me-1"/>Edit default pay</button></div><p className="salary-record-hint">Creating this record does not change the employee's default monthly pay. The issue date and issuing owner are recorded automatically.</p><div className="d-flex justify-content-end gap-2 mt-4"><button className="btn btn-outline-secondary" onClick={() => setRecordEmployee(null)} disabled={saving}>Cancel</button><button className="btn btn-primary" onClick={() => void createRecord()} disabled={saving}>{saving ? "Creating..." : "Create salary record"}</button></div></section></div>}

    {target && <div className="modal-backdrop-custom modal-backdrop-nested" role="presentation" onMouseDown={event => { if (event.target === event.currentTarget && !saving) setTarget(null); }}><section className="edit-modal" role="dialog" aria-modal="true" aria-labelledby="employee-modal-title"><div className="d-flex justify-content-between align-items-start mb-3"><div><h2 id="employee-modal-title">{target.kind === "role" ? "Change employee role" : "Edit default pay"}</h2><p>{target.employee.fullname} · {target.employee.email}</p></div><button className="modal-close" aria-label="Close" onClick={() => setTarget(null)} disabled={saving}><i className="bi bi-x-lg"/></button></div>{target.kind === "role" ? <div><label className="form-label" htmlFor="employee-role">New role</label><select id="employee-role" className="form-select" value={role} onChange={event => setRole(event.target.value as StaffRole)}><option value="STAFF">Staff</option><option value="MANAGER">Manager</option></select></div> : <div><label className="form-label" htmlFor="employee-pay">Default monthly pay</label><input id="employee-pay" className="form-control" type="number" min="0" step="0.01" value={salary} onChange={event => setSalary(event.target.value)} placeholder="Enter default monthly pay"/></div>}<div className="d-flex justify-content-end gap-2 mt-4"><button className="btn btn-outline-secondary" onClick={() => setTarget(null)} disabled={saving}>Cancel</button><button className="btn btn-primary" onClick={() => void save()} disabled={saving}>{saving ? "Saving..." : "Save changes"}</button></div></section></div>}
  </section>;
}
