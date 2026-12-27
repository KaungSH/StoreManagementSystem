import { Navigate, Route, Routes, useLocation } from "react-router-dom";
import { useAuth } from "./context/AuthContext";

import Login from "./pages/auth/Login";
import Register from "./pages/auth/Register";
import PendingActivation from "./pages/auth/PendingActivation";
import Home from "./pages/Home";
import UserActivation from "./pages/users/UserActivation";

import ProtectedRoute from "./routes/ProtectedRoute";
import PendingRoute from "./routes/PendingRoute";
import RoleRoute from "./routes/RoleRoute";
import ProtectedLayout from "./components/ProtectedLayout";
import VerifyEmail from "./pages/auth/VerifyEmail";
import ForgotPassword from "./pages/auth/ForgotPassword";
import ResetPassword from "./pages/auth/ResetPassword";
import NewPassword from "./pages/auth/NewPassword";
import EditProfile from "./pages/users/EditProfile";
import Fired from "./pages/auth/Fired";
import EmployeeManagement from "./pages/users/EmployeeManagement";
import SalaryRecords from "./pages/data/SalaryRecords";
import Stores from "./pages/data/Stores";
import MonthlyReports from "./pages/data/MonthlyReports";
import AttendanceRecords from "./pages/data/AttendanceRecords";
import Items from "./pages/data/Items";
import { ForbiddenPage, NotFoundPage, ServerErrorPage } from "./pages/Errors";
import Reports from "./pages/data/Reports";

function App() {
  const { user, isLoading } = useAuth();
  const location = useLocation();

  if (!isLoading && (user?.isFired || user?.role === "FIRED") && location.pathname !== "/fired") {
    return <Navigate to="/fired" replace />;
  }

  return (
    <Routes>
      <Route path="/403" element={<ForbiddenPage />} />
      <Route path="/500" element={<ServerErrorPage />} />
      <Route path="/404" element={<NotFoundPage />} />
      <Route path="/login" element={<Login />} />

      <Route path="/register" element={<Register />} />

      <Route path="/verify-email" element={<VerifyEmail />} />

      <Route path="/forgot-password" element={<ForgotPassword />} />

      <Route path="/reset-password" element={<ResetPassword />} />

      <Route path="/reset-password/new" element={<NewPassword />} />

      <Route path="/fired" element={<Fired />} />

      <Route element={<PendingRoute />}>
        <Route
          path="/pending-activation"
          element={<PendingActivation />}
        />
      </Route>

      <Route element={<ProtectedRoute />}>
        <Route element={<ProtectedLayout />}>
          <Route path="/home" element={<Home />} />

          <Route path="/profile/edit" element={<EditProfile />} />
          <Route path="/data/attendance-records" element={<AttendanceRecords />} />
          <Route path="/data/items" element={<Items />} />

          <Route element={<RoleRoute allowedRoles={["OWNER"]} />}>
            <Route path="/users/manage" element={<EmployeeManagement />} />
            <Route path="/data/salary-records" element={<SalaryRecords />} />
            <Route path="/data/stores" element={<Stores />} />
            <Route path="/data/monthly-reports" element={<MonthlyReports />} />
            <Route path="/data/reports" element={<Reports />} />
          </Route>

          <Route element={<RoleRoute allowedRoles={["OWNER", "MANAGER"]} />}>
            <Route
              path="/users/activation"
              element={<UserActivation />}
            />
          </Route>
        </Route>
      </Route>

      <Route path="/" element={<Navigate to="/home" replace />} />
      <Route path="*" element={<NotFoundPage />} />
    </Routes>
  );
}

export default App;
