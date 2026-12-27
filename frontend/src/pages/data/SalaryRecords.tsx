import { useCallback, useEffect, useMemo, useState } from "react";
import { toast } from "react-toastify";
import { isAxiosError } from "axios";
import userService from "../../services/userService";
import type { SalaryRecord } from "../../types/user";

function dateLabel(value: string) {
  if (!value) return "—";
  const date = new Date(value);
  return Number.isNaN(date.getTime()) ? value : date.toLocaleString(undefined, { dateStyle: "medium", timeStyle: "short" });
}
export default function SalaryRecords() {
  const [records, setRecords] = useState<SalaryRecord[]>([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState("");
  const [editing, setEditing] = useState<SalaryRecord | null>(null);
  const [amount, setAmount] = useState("");
  const [deleting, setDeleting] = useState<SalaryRecord | null>(null);
  const [saving, setSaving] = useState(false);
  const load = useCallback(async () => {
    try { setRecords(await userService.getSalaryRecords()); }
    catch (error) { toast.error(isAxiosError(error) && error.response?.status === 403 ? "Only the owner can view salary records." : "Unable to load salary records."); }
    finally { setLoading(false); }
  }, []);
  useEffect(() => { void load(); }, [load]);
  const filtered = useMemo(() => {
    const term = search.trim().toLowerCase();
    if (!term) return records;
    return records.filter(record => `${record.issuedTo} ${record.issuedBy} ${record.salaryRecordId}`.toLowerCase().includes(term));
  }, [records, search]);
  const total = records.reduce((sum, record) => sum + Number(record.amount || 0), 0);
  const openEdit = (record: SalaryRecord) => { setEditing(record); setAmount(String(record.amount)); };
  const saveEdit = async () => {
    if (!editing) return;
    const value = Number(amount);
    if (!amount.trim() || !Number.isFinite(value) || value <= 0) { toast.error("Enter an amount greater than zero."); return; }
    try { setSaving(true); const updated = await userService.updateSalaryRecord(editing.salaryRecordId, value); setRecords(current => current.map(r => r.salaryRecordId === updated.salaryRecordId ? updated : r)); setEditing(null); toast.success("Salary record updated."); }
    catch (error) { const data = isAxiosError(error) ? error.response?.data : null; toast.error(typeof data === "string" ? data : "Unable to update salary record."); }
    finally { setSaving(false); }
  };
  const deleteRecord = async () => {
    if (!deleting) return;
    try { setSaving(true); await userService.deleteSalaryRecord(deleting.salaryRecordId); setRecords(current => current.filter(r => r.salaryRecordId !== deleting.salaryRecordId)); setDeleting(null); toast.success("Salary record deleted."); }
    catch { toast.error("Unable to delete salary record."); }
    finally { setSaving(false); }
  };
  return <section>
    <div className="page-heading"><div><div className="eyebrow">DATA MANAGEMENT</div><h1 className="page-title">Salary records</h1><p className="page-subtitle">A history of salary amounts issued to your employees.</p></div><button className="btn btn-outline-primary" onClick={() => void load()}><i className="bi bi-arrow-clockwise me-1"/>Refresh</button></div>
    <div className="salary-record-summary"><div><span>Total records</span><strong>{records.length}</strong></div><div><span>Total issued amount</span><strong>{total.toLocaleString()}</strong></div><div><span>Latest issue</span><strong>{records[0] ? dateLabel(records[0].issuedAt) : "—"}</strong></div></div>
    <div className="salary-record-toolbar"><div className="salary-record-search"><i className="bi bi-search"/><input aria-label="Search salary records" value={search} onChange={event => setSearch(event.target.value)} placeholder="Search employee, owner, or record ID"/></div><span className="employee-count">{filtered.length} records</span></div>
    {loading ? <div className="page-loading">Loading salary records...</div> : filtered.length === 0 ? <div className="empty-state"><i className="bi bi-receipt"/><h2>{records.length ? "No matching records" : "No salary records yet"}</h2><p>{records.length ? "Try another search term." : "Use the Pay button in Employee Management to issue the first salary record."}</p></div> :
      <div className="card employee-table-card"><div className="table-responsive"><table className="table align-middle mb-0"><thead><tr><th>Issued to</th><th>Amount</th><th>Issued at</th><th>Recorded at</th><th>Issued by</th><th>Record ID</th><th className="text-end">Actions</th></tr></thead><tbody>{filtered.map(record => <tr key={record.salaryRecordId}><td><strong className="employee-name">{record.issuedTo}</strong></td><td className="salary-cell">{Number(record.amount).toLocaleString()}</td><td>{dateLabel(record.issuedAt)}</td><td>{dateLabel(record.recordedAt)}</td><td>{record.issuedBy}</td><td><span className="record-id" title={record.salaryRecordId}>{record.salaryRecordId}</span></td><td><div className="d-flex justify-content-end gap-2"><button className="btn btn-sm btn-outline-primary" onClick={() => openEdit(record)} aria-label={`Edit salary record for ${record.issuedTo}`}><i className="bi bi-pencil"/> Edit</button><button className="btn btn-sm btn-outline-danger" onClick={() => setDeleting(record)} aria-label={`Delete salary record for ${record.issuedTo}`}><i className="bi bi-trash"/> Delete</button></div></td></tr>)}</tbody></table></div></div>}
    {editing && <div className="modal-backdrop-custom" role="presentation" onMouseDown={event => { if (event.target === event.currentTarget && !saving) setEditing(null); }}><section className="edit-modal" role="dialog" aria-modal="true" aria-labelledby="salary-record-edit-title"><div className="d-flex justify-content-between align-items-start mb-3"><div><h2 id="salary-record-edit-title">Edit salary record</h2><p>{editing.issuedTo} · {editing.salaryRecordId}</p></div><button className="modal-close" aria-label="Close" onClick={() => setEditing(null)} disabled={saving}><i className="bi bi-x-lg"/></button></div><label className="form-label" htmlFor="salary-record-edit-amount">Salary amount</label><input id="salary-record-edit-amount" className="form-control" type="number" min="0.01" step="0.01" value={amount} onChange={event => setAmount(event.target.value)}/><div className="d-flex justify-content-end gap-2 mt-4"><button className="btn btn-outline-secondary" onClick={() => setEditing(null)} disabled={saving}>Cancel</button><button className="btn btn-primary" onClick={() => void saveEdit()} disabled={saving}>{saving ? "Saving..." : "Save changes"}</button></div></section></div>}
    {deleting && <div className="modal-backdrop-custom" role="presentation" onMouseDown={event => { if (event.target === event.currentTarget && !saving) setDeleting(null); }}><section className="edit-modal" role="dialog" aria-modal="true" aria-labelledby="salary-record-delete-title"><h2 id="salary-record-delete-title">Delete salary record?</h2><p>Are you sure you want to permanently delete the salary record for <strong>{deleting.issuedTo}</strong> ({Number(deleting.amount).toLocaleString()})? This cannot be undone.</p><div className="d-flex justify-content-end gap-2 mt-4"><button className="btn btn-outline-secondary" onClick={() => setDeleting(null)} disabled={saving}>Cancel</button><button className="btn btn-danger" onClick={() => void deleteRecord()} disabled={saving}>{saving ? "Deleting..." : "Delete record"}</button></div></section></div>}
  </section>;
}
