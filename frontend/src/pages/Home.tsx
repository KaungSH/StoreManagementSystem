import { useAuth } from "../context/AuthContext";

export default function Home() {
  const { user } = useAuth();

  const roleLabel = user?.role === "OWNER"
    ? "Owner"
    : user?.role === "MANAGER"
      ? "Manager"
      : "Staff";

  return (
    <section>
      <div className="welcome-panel">
        <div>
          <span className="eyebrow">OVERVIEW</span>
          <h1 className="page-title">Welcome back</h1>
          <p className="page-subtitle">
            You're signed in to your OJT Mini Mart workspace.
          </p>
        </div>
        <div className="welcome-illustration">
          <i className="bi bi-cart3" />
        </div>
      </div>

      <div className="row g-3 mt-2">
        <div className="col-12 col-md-6">
          <div className="summary-card">
            <div className="summary-icon"><i className="bi bi-person-circle" /></div>
            <div className="summary-label">Signed in as</div>
            <div className="summary-value text-break">{user?.email}</div>
          </div>
        </div>
        <div className="col-12 col-md-6">
          <div className="summary-card">
            <div className="summary-icon"><i className="bi bi-shield-check" /></div>
            <div className="summary-label">Account role</div>
            <div className="summary-value">{roleLabel}</div>
          </div>
        </div>
      </div>

      <div className="dashboard-note mt-4">
        <i className="bi bi-info-circle" />
        <span>
          Your workspace is ready. More store management features can be added here as the project grows.
        </span>
      </div>
    </section>
  );
}
