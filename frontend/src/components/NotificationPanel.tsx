import { useEffect, useRef, useState } from "react";
import { Link } from "react-router-dom";
import { toast } from "react-toastify";
import userService from "../services/userService";
import type { PendingUser } from "../types/user";

export default function NotificationPanel() {
  const [pendingUsers, setPendingUsers] = useState<PendingUser[]>([]);
  const [open, setOpen] = useState(false);
  const previousIds = useRef<Set<string> | null>(null);

  useEffect(() => {
    let mounted = true;

    const refresh = async () => {
      try {
        const users = await userService.getPendingUsers();
        if (!mounted) return;

        const ids = new Set(users.map(user => user.userId));
        if (previousIds.current) {
          users
            .filter(user => !previousIds.current!.has(user.userId))
            .forEach(user => toast.info(`${user.fullname} is waiting for account activation.`));
        }

        previousIds.current = ids;
        setPendingUsers(users);
      } catch {
        // The activation page provides the visible error state if the API is unavailable.
      }
    };

    void refresh();
    const timer = window.setInterval(() => void refresh(), 15000);

    return () => {
      mounted = false;
      window.clearInterval(timer);
    };
  }, []);

  return (
    <div className="notification-wrap">
      <button
        className="notification-button"
        type="button"
        aria-label="Show notifications"
        aria-expanded={open}
        onClick={() => setOpen(value => !value)}
      >
        <i className="bi bi-bell" />
        {pendingUsers.length > 0 && (
          <span className="notification-count">{pendingUsers.length}</span>
        )}
      </button>

      {open && (
        <>
          <button
            className="notification-backdrop"
            aria-label="Close notifications"
            onClick={() => setOpen(false)}
          />
          <div className="notification-menu">
            <div className="notification-menu-heading">
              <strong>Notifications</strong>
              <span>{pendingUsers.length} pending</span>
            </div>

            {pendingUsers.length === 0 ? (
              <div className="notification-empty">You're all caught up.</div>
            ) : (
              <div className="notification-list">
                {pendingUsers.slice(0, 5).map(person => (
                  <div className="notification-item" key={person.userId}>
                    <span className="notification-item-icon">
                      <i className="bi bi-person-plus" />
                    </span>
                    <div>
                      <strong>{person.fullname}</strong>
                      <p>New staff registration</p>
                    </div>
                  </div>
                ))}
              </div>
            )}

            {pendingUsers.length > 0 && (
              <Link
                to="/users/activation"
                className="notification-footer"
                onClick={() => setOpen(false)}
              >
                Review pending registrations
                <i className="bi bi-arrow-right" />
              </Link>
            )}
          </div>
        </>
      )}
    </div>
  );
}
