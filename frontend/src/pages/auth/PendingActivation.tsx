import { useAuth } from "../../context/AuthContext";

export default function PendingActivation() {

  const { logout } = useAuth();

  return (

    <div className="container min-vh-100 d-flex justify-content-center align-items-center">

      <div className="text-center">

        <h3>Wait for Your Account to be Activated</h3>

        <p className="text-muted mt-3">
          Your account has been successfully registered.
        </p>

        <p className="text-muted">
          Please wait for an owner or manager to activate your account.
        </p>

        <button
          className="btn btn-outline-secondary mt-3"
          onClick={logout}
        >
          Logout
        </button>

      </div>

    </div>

  );
}
