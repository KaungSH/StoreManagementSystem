import { Navigate, Outlet } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

export default function PendingRoute() {

  const { user, isLoading } = useAuth();

  if (isLoading) {
    return <p className="text-center mt-5">Loading...</p>;
  }

  if (!user) {
    return <Navigate to="/login" replace />;
  }

  if (user.isFired || user.role === "FIRED") {    return <Navigate to="/fired" replace />;  }  if (user.isActive) {
    return <Navigate to="/home" replace />;
  }

  return <Outlet />;

}
