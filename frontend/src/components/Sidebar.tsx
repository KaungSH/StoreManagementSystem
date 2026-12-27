import { useEffect, useState } from "react";
import { NavLink, useLocation } from "react-router-dom";
import { useAuth } from "../context/AuthContext";
import userService from "../services/userService";

export default function Sidebar() {
    const { user } = useAuth();
    const location = useLocation();
    const canManageUsers = user?.role === "OWNER" || user?.role === "MANAGER";
    const [pendingCount, setPendingCount] = useState(0);
    useEffect(() => {
        if (!canManageUsers) return;
        let active = true;
        const refresh = () => userService.getPendingUsers().then(rows => { if (active) setPendingCount(rows.length); }).catch(() => { if (active) setPendingCount(0); });
        refresh();
        window.addEventListener("pending-users-updated", refresh);
        return () => { active = false; window.removeEventListener("pending-users-updated", refresh); };
    }, [canManageUsers, location.pathname]);
    const linkClass = ({ isActive }: { isActive: boolean }) => `nav-link ${isActive ? "active" : ""}`;
    return <aside className="app-sidebar">
        <div className="sidebar-section-label">WORKSPACE</div>
        <nav className="nav nav-pills flex-column gap-1">
            <NavLink to="/home" className={linkClass}><i className="bi bi-grid-1x2" /> Dashboard</NavLink>
            {user?.role === "OWNER" && <NavLink to="/users/manage" className={linkClass}><i className="bi bi-people" /> Employee management</NavLink>}
            <div className="sidebar-divider" /><div className="sidebar-section-label">DATA</div>
            <NavLink to="/data/items" className={linkClass}><i className="bi bi-box-seam" /> Items</NavLink>
            {user?.role === "OWNER" && <>
                <NavLink to="/data/salary-records" className={linkClass}><i className="bi bi-receipt-cutoff" /> Salary records</NavLink>
                <NavLink to="/data/attendance-records" className={linkClass}><i className="bi bi-calendar-check" /> Attendance records</NavLink>
                <NavLink to="/data/stores" className={linkClass}><i className="bi bi-shop" /> Stores</NavLink>
                <NavLink to="/data/monthly-reports" className={linkClass}><i className="bi bi-file-earmark-bar-graph" /> Monthly reports</NavLink>
                <NavLink to="/data/reports" className={linkClass}><i className="bi bi-clipboard-data" /> Reports</NavLink>
            </>}
            {user?.role !== "OWNER" && <NavLink to="/data/attendance-records" className={linkClass}><i className="bi bi-calendar-check" /> Attendance records</NavLink>}
            {canManageUsers && <NavLink to="/users/activation" className={linkClass}><i className="bi bi-person-check" /> Pending registrations{pendingCount > 0 && <span className="ms-auto badge rounded-pill text-bg-danger">{pendingCount}</span>}</NavLink>}
            <NavLink to="/profile/edit" className={linkClass}><i className="bi bi-person-gear" /> Edit Profile</NavLink>
        </nav>
        <div className="sidebar-footer"><div className="sidebar-footer-mark"><i className="bi bi-cart3" /></div><div><div className="sidebar-footer-title">OJT Mini Mart</div><div className="sidebar-muted">Management system</div></div></div>
    </aside>;
}
