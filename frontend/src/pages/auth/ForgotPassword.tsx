import { useState } from "react";
import { isAxiosError } from "axios";
import { Link, useNavigate } from "react-router-dom";
import { toast } from "react-toastify";

import otpService from "../../services/otpService";

export default function ForgotPassword() {

    const navigate = useNavigate();

    const [email, setEmail] = useState("");
    const [isLoading, setIsLoading] = useState(false);

    const handleSubmit = async (
        event: React.FormEvent<HTMLFormElement>
    ) => {

        event.preventDefault();

        try {

            setIsLoading(true);

            await otpService.requestPasswordReset({
                email: email.trim()
            });

            toast.success(
                "If your account exists, a password-reset OTP will be sent."
            );

            navigate("/reset-password", {
                state: {
                    email: email.trim()
                }
            });

        } catch (error) {

            if (isAxiosError(error)) {

                toast.error(
                    error.response?.data?.message ||
                    error.response?.data ||
                    "Unable to process your request."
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
                    Forgot Password?
                </h3>

                <p className="text-muted text-center">
                    Enter your registered email address.
                    We'll send you a password-reset OTP.
                </p>

                <form onSubmit={handleSubmit}>

                    <div className="mb-3">
                        <label className="form-label">
                            Email Address
                        </label>

                        <input
                            type="email"
                            className="form-control"
                            value={email}
                            onChange={e => setEmail(e.target.value)}
                            required
                        />
                    </div>

                    <button
                        type="submit"
                        className="btn btn-primary w-100"
                        disabled={isLoading}
                    >
                        {isLoading ? "Sending..." : "Send OTP"}
                    </button>

                </form>

                <div className="text-center mt-3">
                    <Link to="/login">Back to Login</Link>
                </div>

            </div>

        </div>
    );
}