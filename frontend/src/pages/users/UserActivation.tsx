import { useCallback, useEffect, useState } from "react";
import { isAxiosError } from "axios";
import { toast } from "react-toastify";

import userService from "../../services/userService";
import { API_ORIGIN } from "../../services/api";
import { useAuth } from "../../context/AuthContext";
import type { PendingUser, StaffRole } from "../../types/user";

export default function UserActivation() {
  const { user } = useAuth();
  const [users, setUsers] = useState<PendingUser[]>([]);
  const [salaries, setSalaries] = useState<Record<string, string>>({});
  const [roles, setRoles] = useState<Record<string, StaffRole>>({});
  const [loading, setLoading] = useState(true);
  const [activatingId, setActivatingId] = useState<string | null>(null);

  const isOwner = user?.role === "OWNER";

  const loadUsers = useCallback(async () => {
    try {
      const data = await userService.getPendingUsers();
      setUsers(data);
    } catch (error) {
      if (isAxiosError(error) && error.response?.status === 403) {
        toast.error("You do not have permission to view pending users.");
      } else {
        toast.error("Unable to load pending users.");
      }
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    void loadUsers();
  }, [loadUsers]);

  const handleActivate = async (pendingUser: PendingUser) => {
    const rawSalary = salaries[pendingUser.userId] ?? "";
    const salary = Number(rawSalary);

    if (rawSalary.trim() === "" || !Number.isFinite(salary) || salary < 0) {
      toast.error("Please enter a valid salary.");
      return;
    }

    try {
      setActivatingId(pendingUser.userId);

      await userService.activateUser(pendingUser.userId, {
        salary,
        role: isOwner ? (roles[pendingUser.userId] ?? "STAFF") : "STAFF",
      });

      toast.success(`${pendingUser.fullname} activated successfully.`);
      setUsers(current =>
        current.filter(item => item.userId !== pendingUser.userId)
      );
      window.dispatchEvent(new Event("pending-users-updated"));
    } catch (error) {
      const message = isAxiosError(error)
        ? error.response?.data?.message ??
          (typeof error.response?.data === "string" ? error.response.data : null) ??
          "Unable to activate this user."
        : "Something went wrong.";

      toast.error(message);
    } finally {
      setActivatingId(null);
    }
  };

  if (loading) {
    return <div className="page-loading">Loading pending staff members...</div>;
  }

  return (
    <section>
      <div className="page-heading">
        <div>
          <h1 className="page-title">User Activation</h1>
          <p className="page-subtitle">
            Review new staff registrations and activate their accounts.
          </p>
        </div>
        <span className="badge text-bg-warning fs-6">
          {users.length} pending
        </span>
      </div>

      {users.length === 0 ? (
        <div className="empty-state">
          <i className="bi bi-person-check" />
          <h2>All caught up</h2>
          <p>There are no staff accounts waiting for activation.</p>
          <button className="btn btn-outline-primary" onClick={() => {
            setLoading(true);
            void loadUsers();
          }}>
            Refresh
          </button>
        </div>
      ) : (
        <div className="row g-3">
          {users.map(employee => (
            <div className="col-12 col-xl-6" key={employee.userId}>
              <article className="card employee-card h-100">
                <div className="card-body">
                  <div className="d-flex align-items-center gap-3 mb-4">
                    <img
                      src={
                        employee.profileImgPath
                          ? `${API_ORIGIN}${employee.profileImgPath}`
                          : "/default-profile.svg"
                      }
                      onError={event => {
                        event.currentTarget.src = "/default-profile.svg";
                      }}
                      alt=""
                      className="employee-avatar"
                    />
                    <div className="min-w-0">
                      <h2 className="employee-name">{employee.fullname}</h2>
                      <p className="employee-email">{employee.email}</p>
                    </div>
                    <span className="badge text-bg-warning ms-auto">Pending</span>
                  </div>

                  <div className="mb-3">
                    <label className="form-label" htmlFor={`salary-${employee.userId}`}>
                      Monthly salary
                    </label>
                    <input
                      id={`salary-${employee.userId}`}
                      type="number"
                      className="form-control"
                      min="0"
                      step="0.01"
                      value={salaries[employee.userId] ?? ""}
                      onChange={event => setSalaries(current => ({
                        ...current,
                        [employee.userId]: event.target.value,
                      }))}
                      placeholder="Enter monthly salary"
                    />
                  </div>

                  <div className="mb-3">
                    <label className="form-label" htmlFor={`role-${employee.userId}`}>
                      {isOwner ? "Assign role" : "Role"}
                    </label>
                    {isOwner ? (
                      <select
                        id={`role-${employee.userId}`}
                        className="form-select"
                        value={roles[employee.userId] ?? "STAFF"}
                        onChange={event => setRoles(current => ({
                          ...current,
                          [employee.userId]: event.target.value as StaffRole,
                        }))}
                      >
                        <option value="STAFF">Staff</option>
                        <option value="MANAGER">Manager</option>
                      </select>
                    ) : (
                      <input className="form-control" value="Staff" disabled readOnly />
                    )}
                  </div>

                  <button
                    className="btn btn-primary w-100"
                    disabled={activatingId !== null}
                    onClick={() => void handleActivate(employee)}
                  >
                    {activatingId === employee.userId ? "Activating..." : "Activate account"}
                  </button>
                </div>
              </article>
            </div>
          ))}
        </div>
      )}
    </section>
  );
}
