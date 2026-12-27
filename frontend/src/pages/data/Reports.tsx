import { useState } from "react";
import api from "../../services/api";

type ReportKind = "attendance" | "salaries" | "monthly";
type ReportRow = Record<string, string | number | null>;

export default function Reports() {
  const [kind, setKind] = useState<ReportKind>("attendance");
  const [startDate, setStartDate] = useState("");
  const [endDate, setEndDate] = useState("");
  const [storeId, setStoreId] = useState("");
  const [employeeId, setEmployeeId] = useState("");
  const [year, setYear] = useState(String(new Date().getFullYear()));
  const [rows, setRows] = useState<ReportRow[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [pdfLoading, setPdfLoading] = useState(false);


  const downloadPdf = async () => {
    setPdfLoading(true);
    setError("");

    try {
      let endpoint = "";
      let params: Record<string, string | undefined> = {};
      let filename = "";

      if (kind === "attendance") {
        if (!startDate || !endDate) {
          throw new Error("Choose both start and end dates.");
        }

        endpoint = "/reports/attendance/pdf";
        params = {
          startDate,
          endDate,
          storeId: storeId || undefined,
        };
        filename = "attendance-report.pdf";

      } else if (kind === "salaries") {
        if (!startDate || !endDate) {
          throw new Error("Choose both start and end dates.");
        }

        endpoint = "/reports/salaries/pdf";
        params = {
          startDate,
          endDate,
          employeeId: employeeId || undefined,
        };
        filename = "salary-report.pdf";

      } else {
        endpoint = "/reports/monthly/pdf";
        params = {
          year: year || undefined,
          storeId: storeId || undefined,
        };
        filename = "monthly-report.pdf";
      }

      const response = await api.get(endpoint, {
        params,
        responseType: "blob",
      });

      const blob = new Blob([response.data], {
        type: "application/pdf",
      });

      const url = window.URL.createObjectURL(blob);

      const link = document.createElement("a");
      link.href = url;
      link.download = filename;

      document.body.appendChild(link);
      link.click();
      link.remove();

      window.URL.revokeObjectURL(url);

    } catch (e: any) {
      let message = "Unable to download the PDF report.";

      if (e?.response?.data instanceof Blob) {
        try {
          const errorText = await e.response.data.text();
          const errorData = JSON.parse(errorText);
          message = errorData.message ?? message;
        } catch {
          // Keep the default error message.
        }
      } else {
        message = e?.response?.data?.message
          ?? e?.message
          ?? message;
      }

      setError(message);

    } finally {
      setPdfLoading(false);
    }
  };


  const generate = async () => {
    setLoading(true);
    setError("");
    setRows([]);
    try {
      let response;
      if (kind === "attendance") {
        if (!startDate || !endDate) throw new Error("Choose both start and end dates.");
        response = await api.get("/reports/attendance", { params: { startDate, endDate, storeId: storeId || undefined } });
      } else if (kind === "salaries") {
        if (!startDate || !endDate) throw new Error("Choose both start and end dates.");
        response = await api.get("/reports/salaries", { params: { startDate, endDate, employeeId: employeeId || undefined } });
      } else {
        response = await api.get("/reports/monthly", { params: { year: year || undefined, storeId: storeId || undefined } });
      }
      setRows(Array.isArray(response.data) ? response.data : []);
    } catch (e: any) {
      setError(e?.response?.data?.message ?? e?.message ?? "Unable to generate the report.");
    } finally {
      setLoading(false);
    }
  };

  const columns = rows.length ? Object.keys(rows[0]) : [];

  return (
    <div className="container-fluid py-3">
      <div className="d-flex flex-wrap justify-content-between align-items-center mb-3">
        <div><h1 className="h3 mb-1">Reports</h1><p className="text-secondary mb-0">Generate reports from database stored procedures.</p></div>
      </div>

      <div className="card border-0 shadow-sm mb-4">
        <div className="card-body">
          <div className="mb-3">
            <label className="form-label">Report type</label>
            <select className="form-select" value={kind} onChange={e => setKind(e.target.value as ReportKind)}>
              <option value="attendance">Attendance records</option>
              <option value="salaries">Salary records</option>
              <option value="monthly">Monthly reports</option>
            </select>
          </div>

          {kind !== "monthly" ? (
            <div className="row g-3">
              <div className="col-md-3"><label className="form-label">Start date</label><input type="date" className="form-control" value={startDate} onChange={e => setStartDate(e.target.value)} /></div>
              <div className="col-md-3"><label className="form-label">End date</label><input type="date" className="form-control" value={endDate} onChange={e => setEndDate(e.target.value)} /></div>
              {kind === "attendance" ? (
                <div className="col-md-4"><label className="form-label">Store ID (optional)</label><input className="form-control" value={storeId} onChange={e => setStoreId(e.target.value)} placeholder="All stores" /></div>
              ) : (
                <div className="col-md-4"><label className="form-label">Employee ID (optional)</label><input className="form-control" value={employeeId} onChange={e => setEmployeeId(e.target.value)} placeholder="All employees" /></div>
              )}
            </div>
          ) : (
            <div className="row g-3">
              <div className="col-md-3"><label className="form-label">Year (optional)</label><input type="number" min="2000" max="2100" className="form-control" value={year} onChange={e => setYear(e.target.value)} /></div>
              <div className="col-md-5"><label className="form-label">Store ID (optional)</label><input className="form-control" value={storeId} onChange={e => setStoreId(e.target.value)} placeholder="All stores" /></div>
            </div>
          )}
          <div className="d-flex gap-2 mt-3">
            <button
              className="btn btn-primary"
              onClick={generate}
              disabled={loading || pdfLoading}
            >
              {loading ? "Generating..." : "Generate report"}
            </button>

            <button
              className="btn btn-success"
              onClick={downloadPdf}
              disabled={loading || pdfLoading}
            >
              {pdfLoading ? "Downloading..." : "Download PDF"}
            </button>
          </div>
          {error && <div className="alert alert-danger mt-3 mb-0">{error}</div>}
        </div>
      </div>

      <div className="card border-0 shadow-sm">
        <div className="card-body">
          <h2 className="h5 mb-3">Report results</h2>
          {loading ? <p className="text-secondary">Loading report...</p> :
            rows.length === 0 ? <p className="text-secondary mb-0">No report data to display.</p> :
              <div className="table-responsive">
                <table className="table table-hover align-middle">
                  <thead><tr>{columns.map(column => <th key={column}>{column.replace(/([A-Z])/g, " $1").replace(/^./, c => c.toUpperCase())}</th>)}</tr></thead>
                  <tbody>{rows.map((row, index) => <tr key={index}>{columns.map(column => <td key={column}>{row[column] == null ? "—" : String(row[column])}</td>)}</tr>)}</tbody>
                </table>
              </div>
          }
        </div>
      </div>
    </div>
  );
}
