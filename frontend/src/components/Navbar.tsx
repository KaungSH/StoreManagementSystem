import { Link } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import { API_ORIGIN } from "../services/api";

const DEFAULT_PROFILE_IMAGE = "/default-profile.svg";
function profileUrl(path?: string | null) {
  if (!path) return DEFAULT_PROFILE_IMAGE;
  if (/^https?:\/\//i.test(path)) return path;
  return `${API_ORIGIN}${path.startsWith("/") ? path : `/${path}`}`;
}

export default function Navbar() {
  const { user, logout } = useAuth();
  const displayRole = user?.role === "OWNER" ? "Owner" : user?.role === "MANAGER" ? "Manager" : "Staff";

  return (
    <header className="app-navbar">
      <Link to="/home" className="navbar-brand app-brand">
        <span className="brand-mark"><i className="bi bi-cart3" /></span>
        <span>OJT Mini Mart</span>
      </Link>
      <div className="navbar-right">
        <div className="navbar-user">
          <img
            className="navbar-user-avatar"
            src={profileUrl(user?.profileImgPath)}
            alt=""
            onError={event => { event.currentTarget.onerror = null; event.currentTarget.src = DEFAULT_PROFILE_IMAGE; }}
          />
          <div className="navbar-user-copy">
            <div className="navbar-user-email">{user?.fullname || user?.email}</div>
            <div className="navbar-user-role">{displayRole}</div>
          </div>
        </div>
        <button className="btn btn-sm navbar-logout-btn" onClick={() => void logout()}>
          <i className="bi bi-box-arrow-right me-1" />Logout
        </button>
      </div>
    </header>
  );
}
