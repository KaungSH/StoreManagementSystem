import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { z } from "zod";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { isAxiosError } from "axios";
import { toast } from "react-toastify";
import authService from "../../services/authService";
import { useLocation } from "react-router-dom";

import { useAuth } from "../../context/AuthContext";

const loginSchema = z.object({
  email: z
    .string()
    .min(1, "Email is required")
    .email("Please enter a valid email address"),

  password: z
    .string()
    .min(1, "Password is required"),
});


type LoginFormData = z.infer<typeof loginSchema>;

export default function Login() {

  const location = useLocation();
  const message = location.state?.message as string | undefined;

  const { login, isAuthenticated, isLoading } = useAuth();
  const navigate = useNavigate();

  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<LoginFormData>({
    resolver: zodResolver(loginSchema),
  });

  const onSubmit = async (data: LoginFormData) => {

    try {

      await login(data);

     // The AuthContext has now updated the user.
     const currentUser = await authService.getCurrentUser();

     if (currentUser.isFired || currentUser.role === "FIRED") {
       navigate("/fired", { replace: true });
     } else if (!currentUser.isActive) {
     navigate("/pending-activation", { replace: true });
     } else {
     navigate("/home", { replace: true });
     }

    } catch (error) {

      if (isAxiosError(error)) {

        if (error.response?.status === 401) {
          toast.error("Invalid email or password.");
        } else {
          toast.error(
            error.response?.data?.message ||
            "Unable to log in. Please try again."
          );
        }

      } else {

        toast.error("Something went wrong.");

      }

    }

  };

  if (isLoading) {
    return <div className="text-center mt-5">Loading...</div>;
  }

  if (isAuthenticated) {
    return <Navigate to="/home" replace />;
  }

  {message && (
    <div className="alert alert-success">
        {message}
    </div>
  )}

  return (
    
    <div className="container d-flex justify-content-center align-items-center min-vh-100">

      <div className="card shadow-sm p-4" style={{ width: "100%", maxWidth: "420px" }}>

        <h2 className="text-center mb-4">Login</h2>

        <form onSubmit={handleSubmit(onSubmit)} noValidate>

          {/* Email */}
          <div className="mb-3">

            <label htmlFor="email" className="form-label">
              Email address
            </label>

            <input
              id="email"
              type="email"
              className={`form-control ${errors.email ? "is-invalid" : ""}`}
              placeholder="Enter your email"
              {...register("email")}
            />

            {errors.email && (
              <div className="invalid-feedback">
                {errors.email.message}
              </div>
            )}

          </div>

          {/* Password */}
          <div className="mb-3">

            <label htmlFor="password" className="form-label">
              Password
            </label>

            <input
              id="password"
              type="password"
              className={`form-control ${errors.password ? "is-invalid" : ""}`}
              placeholder="Enter your password"
              {...register("password")}
            />
            

            {errors.password && (
              <div className="invalid-feedback">
                {errors.password.message}
              </div>
            )}

          </div>

          <div className="text-end mb-3">

              <Link
                  to="/forgot-password"
                  className="text-decoration-none"
              >
                  Forgot Password?
              </Link>

          </div>

          <button
            type="submit"
            className="btn btn-primary w-100"
            disabled={isSubmitting}
          >
            {isSubmitting ? "Logging in..." : "Login"}
          </button>

        </form>

        <div className="text-center mt-3">
          Don't have an account?{" "}
          <Link to="/register">Register</Link>
        </div>

      </div>

    </div>
  );

}