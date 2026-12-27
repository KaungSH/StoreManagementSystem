import { useState } from "react";
import { isAxiosError } from "axios";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { toast } from "react-toastify";

import otpService from "../../services/otpService";

export default function NewPassword() {

    const location = useLocation();
    const navigate = useNavigate();

    const email = location.state?.email as string | undefined;
    const resetToken = location.state?.resetToken as string | undefined;

    const [password, setPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");

    const [isLoading, setIsLoading] = useState(false);

    if (!email || !resetToken) {
        return (
            <div className="container mt-5 text-center">

                <h4>Password reset session not found.</h4>

                <Link
                    to="/forgot-password"
                    className="btn btn-primary mt-3"
                >
                    Start Again
                </Link>

            </div>
        );
    }

    const handleSubmit = async (
        event: React.FormEvent<HTMLFormElement>
    ) => {

        event.preventDefault();

        if (password.length < 8 || password.length > 25) {
            toast.error("Password must contain 8 to 25 characters.");
            return;
        }

        if (password !== confirmPassword) {
            toast.error("Passwords do not match.");
            return;
        }

        try {

            setIsLoading(true);

            await otpService.confirmPasswordReset({
                email,
                resetToken,
                newPassword: password
            });

            toast.success("Password changed successfully!");

            navigate("/login", {
                replace: true,
                state: {
                    message: "Your password has been changed. Please log in."
                }
            });

        } catch (error) {

            if (isAxiosError(error)) {

                toast.error(
                    error.response?.data?.message ||
                    error.response?.data ||
                    "Unable to change password."
                );

            } else {

                toast.error("Something went wrong.");

            }

        } finally {

            setIsLoading(false);

        }
    };

    return (
        <div className="container d-flex justify-content-center align-items-center min-vh-100">

            <div className="card shadow-sm p-4" style={{ width: "100%", maxWidth: "420px" }}>

                <h3 className="text-center mb-3">
                    Create New Password
                </h3>

                <form onSubmit={handleSubmit}>

                    <div className="mb-3">

                        <label className="form-label">
                            New Password
                        </label>

                        <input
                            type="password"
                            className="form-control"
                            value={password}
                            onChange={e => setPassword(e.target.value)}
                            minLength={8}
                            maxLength={25}
                            required
                        />

                    </div>

                    <div className="mb-3">

                        <label className="form-label">
                            Confirm New Password
                        </label>

                        <input
                            type="password"
                            className="form-control"
                            value={confirmPassword}
                            onChange={e => setConfirmPassword(e.target.value)}
                            minLength={8}
                            maxLength={25}
                            required
                        />

                    </div>

                    <button
                        type="submit"
                        className="btn btn-primary w-100"
                        disabled={isLoading}
                    >
                        {isLoading ? "Changing Password..." : "Change Password"}
                    </button>

                </form>

            </div>

        </div>
    );
}