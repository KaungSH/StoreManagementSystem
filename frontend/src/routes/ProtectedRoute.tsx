import { Navigate, Outlet } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function ProtectedRoute() {

  const { user, isLoading } = useAuth();

  if (isLoading) {
    return <div className="text-center mt-5">Loading...</div>;
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (user.isFired || user.role === "FIRED") {    return <Navigate to="/fired" replace />;  }  if (!user.isActive) {
    return <Navigate to="/pending-activation" replace />;
  }

  return <Outlet />;

}