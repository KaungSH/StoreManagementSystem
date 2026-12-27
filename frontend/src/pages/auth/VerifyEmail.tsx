import { useEffect, useState } from "react";
import { isAxiosError } from "axios";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { toast } from "react-toastify";

import otpService from "../../services/otpService";

export default function VerifyEmail() {

    const location = useLocation();
    const navigate = useNavigate();

    const email = location.state?.email as string | undefined;

    const [otp, setOtp] = useState("");
    const [countdown, setCountdown] = useState(60);

    const [isVerifying, setIsVerifying] = useState(false);
    const [isResending, setIsResending] = useState(false);

    useEffect(() => {

        if (countdown <= 0) {
            return;
        }

        const timer = window.setTimeout(() => {
            setCountdown(previous => previous - 1);
        }, 1000);

        return () => window.clearTimeout(timer);

    }, [countdown]);

    if (!email) {
        return (
            <div className="container mt-5 text-center">
                <h4>Verification email not found.</h4>

                <Link to="/register" className="btn btn-primary mt-3">
                    Register Again
                </Link>
            </div>
        );
    }

    const handleVerify = async (
        event: React.FormEvent<HTMLFormElement>
    ) => {

        event.preventDefault();

        if (!/^\d{6}$/.test(otp)) {
            toast.error("Please enter a valid six-digit OTP.");
            return;
        }

        try {

            setIsVerifying(true);

            await otpService.verifyRegistrationOtp({
                email,
                otp
            });

            toast.success("Email verified successfully!");

            navigate("/login", {
                replace: true,
                state: {
                    message: "Your email has been verified. Please wait for account activation."
                }
            });

        } catch (error) {

            if (isAxiosError(error)) {

                toast.error(
                    error.response?.data?.message ||
                    error.response?.data ||
                    "OTP verification failed."
                );

            } else {

                toast.error("Something went wrong.");

            }

        } finally {

            setIsVerifying(false);

        }
    };

    const handleResend = async () => {

        try {

            setIsResending(true);

            await otpService.resendRegistrationOtp({
                email
            });

            setCountdown(60);

            toast.success(
                "If your account requires verification, a new OTP will be sent."
            );

        } catch (error) {

            if (isAxiosError(error)) {

                toast.error(
                    error.response?.data?.message ||
                    error.response?.data ||
                    "Unable to resend OTP."
                );

            } else {

                toast.error("Something went wrong.");

            }

        } finally {

            setIsResending(false);

        }
    };

    return (
        <div className="container d-flex justify-content-center align-items-center min-vh-100">

            <div className="card shadow-sm p-4" style={{ width: "100%", maxWidth: "420px" }}>

                <h3 className="text-center mb-3">
                    Verify Your Email
                </h3>

                <p className="text-center text-muted">
                    We sent a six-digit OTP to:
                    <br />
                    <strong>{email}</strong>
                </p>

                <form onSubmit={handleVerify}>

                    <div className="mb-3">
                        <label className="form-label">
                            Verification Code
                        </label>

                        <input
                            type="text"
                            className="form-control text-center"
                            placeholder="000000"
                            value={otp}
                            onChange={e =>
                                setOtp(
                                    e.target.value
                                        .replace(/\D/g, "")
                                        .slice(0, 6)
                                )
                            }
                            inputMode="numeric"
                            maxLength={6}
                            required
                        />
                    </div>

                    <button
                        type="submit"
                        className="btn btn-primary w-100"
                        disabled={isVerifying || otp.length !== 6}
                    >
                        {isVerifying ? "Verifying..." : "Verify Email"}
                    </button>

                </form>

                <div className="text-center mt-3">

                    {countdown > 0 ? (

                        <span className="text-muted">
                            Resend OTP in {countdown}s
                        </span>

                    ) : (

                        <button
                            type="button"
                            className="btn btn-link"
                            onClick={handleResend}
                            disabled={isResending}
                        >
                            {isResending ? "Sending..." : "Resend OTP"}
                        </button>

                    )}

                </div>

                <div className="text-center mt-2">
                    <Link to="/login">Back to Login</Link>
                </div>

            </div>

        </div>
    );
}