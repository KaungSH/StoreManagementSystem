import { useCallback,useEffect,useMemo,useState } from "react";
import { isAxiosError } from "axios";
import { toast } from "react-toastify";
import attendanceService from "../../services/attendanceService";
import storeService from "../../services/storeService";
import { useAuth } from "../../context/AuthContext";
import type { AttendanceRecord } from "../../types/attendance";
import type { Store } from "../../types/store";

export default function AttendanceRecords(){
 const {user}=useAuth();const [records,setRecords]=useState<AttendanceRecord[]>([]);const [stores,setStores]=useState<Store[]>([]);
 const [storeId,setStoreId]=useState("");const [filter,setFilter]=useState("ALL");const [loading,setLoading]=useState(true);const [busy,setBusy]=useState(false);
 const owner=user?.role==="OWNER";
 const load=useCallback(async()=>{try{const [r,s]=await Promise.all([attendanceService.list(),storeService.getStores()]);setRecords(r);setStores(s);setStoreId(v=>v||s[0]?.storeId||"");}catch{toast.error("Unable to load attendance records.");}finally{setLoading(false);}},[]);
 useEffect(()=>{void load();},[load]);
 const today=new Date();const todayKey=`${today.getFullYear()}-${String(today.getMonth()+1).padStart(2,"0")}-${String(today.getDate()).padStart(2,"0")}`;const open=records.find(r=>r.userId===user?.userId&&r.status==="OPENED"&&r.date===todayKey);
 const shown=useMemo(()=>records.filter(r=>filter==="ALL"||r.status===filter),[records,filter]);
 const act=async(kind:"in"|"out")=>{try{setBusy(true);if(kind==="in"){if(!storeId){toast.error("Select a store first.");return;}await attendanceService.checkIn(storeId);toast.success("Attendance started.");}else{await attendanceService.checkOut();toast.success("Attendance closed.");}await load();}catch(e){toast.error(isAxiosError(e)?String(e.response?.data?.message??"Unable to update attendance."):"Unable to update attendance.");}finally{setBusy(false);}};
 const remove=async(r:AttendanceRecord)=>{if(!window.confirm(`Delete attendance for ${r.employeeName} on ${r.date}?`))return;try{await attendanceService.remove(r.attendanceRecordId);setRecords(v=>v.filter(x=>x.attendanceRecordId!==r.attendanceRecordId));toast.success("Attendance record deleted.");}catch{toast.error("Unable to delete record.");}};
 return <section><div className="page-heading"><div><div className="eyebrow">WORKFORCE</div><h1 className="page-title">Attendance records</h1><p className="page-subtitle">Track daily arrivals and departures.</p></div></div>
 {!owner&&<div className="card border-0 shadow-sm mb-4"><div className="card-body d-flex flex-wrap align-items-end gap-3"><div className="flex-grow-1"><label className="form-label">Store</label><select className="form-select" value={storeId} onChange={e=>setStoreId(e.target.value)}><option value="">Select store</option>{stores.map(s=><option key={s.storeId} value={s.storeId}>{s.name}</option>)}</select></div>{open?<button className="btn btn-outline-danger" disabled={busy} onClick={()=>void act("out")}><i className="bi bi-box-arrow-right me-1"/>Check out</button>:<button className="btn btn-primary" disabled={busy||!storeId} onClick={()=>void act("in")}><i className="bi bi-box-arrow-in-right me-1"/>Check in</button>}</div>{open&&<div className="card-footer bg-transparent text-success small">Shift opened at {open.arrivedAt} · {open.storeName}</div>}</div>}
 <div className="salary-record-toolbar"><select className="form-select form-select-sm" style={{width:170}} value={filter} onChange={e=>setFilter(e.target.value)}><option value="ALL">All records</option><option value="OPENED">Opened</option><option value="CLOSED">Closed</option></select><span className="employee-count">{shown.length} records</span></div>
 {loading?<div className="page-loading">Loading attendance...</div>:shown.length===0?<div className="empty-state"><i className="bi bi-calendar-check"/><h2>No attendance records</h2><p>There are no records in this view.</p></div>:<div className="table-responsive card border-0 shadow-sm"><table className="table table-hover align-middle mb-0"><thead><tr><th>Date</th>{owner&&<th>Employee</th>}<th>Store</th><th>Arrival</th><th>Departure</th><th>Status</th>{owner&&<th className="text-end">Action</th>}</tr></thead><tbody>{shown.map(r=><tr key={r.attendanceRecordId}><td>{r.date}</td>{owner&&<td className="fw-semibold">{r.employeeName}</td>}<td>{r.storeName}</td><td>{r.arrivedAt}</td><td>{r.leavedAt??<span className="text-muted">Not checked out</span>}</td><td><span className={`badge ${r.status==="OPENED"?"text-bg-success":"text-bg-secondary"}`}>{r.status}</span></td>{owner&&<td className="text-end"><button className="btn btn-sm btn-outline-danger" onClick={()=>void remove(r)}><i className="bi bi-trash"/></button></td>}</tr>)}</tbody></table></div>}
 </section>;
}
