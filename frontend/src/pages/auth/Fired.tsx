import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../../context/AuthContext";

export default function Fired() {
  const { logout } = useAuth();
  const navigate = useNavigate();
  const [isLoggingOut, setIsLoggingOut] = useState(false);

  const handleLogout = async () => {
    setIsLoggingOut(true);
    try {
      await logout();
      navigate("/login", { replace: true });
    } finally {
      setIsLoggingOut(false);
    }
  };

  return (
    <main className="fired-page">
      <section className="fired-card">
        <div className="fired-icon"><i className="bi bi-person-x" /></div>
        <p className="eyebrow">OJT MINI MART</p>
        <h1>Your employment has ended</h1>
        <p>
          This account is no longer active. Access to the OJT Mini Mart workspace
          has been disabled. Please contact the store owner if you believe this
          is a mistake.
        </p>
        <button
          type="button"
          className="btn btn-primary"
          disabled={isLoggingOut}
          onClick={() => void handleLogout()}
        >
          <i className="bi bi-box-arrow-right me-2" />
          {isLoggingOut ? "Logging out..." : "Log out"}
        </button>
      </section>
    </main>
  );
}