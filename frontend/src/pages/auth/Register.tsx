import { useState } from "react";
import { isAxiosError } from "axios";
import { Link, useNavigate } from "react-router-dom";
import { toast } from "react-toastify";

import api from "../../services/api";

export default function Register() {

    const navigate = useNavigate();

    const [fullName, setFullName] = useState("");
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [profileImage, setProfileImage] = useState<File | null>(null);

    const [isLoading, setIsLoading] = useState(false);

    const handleRegister = async (
        event: React.FormEvent<HTMLFormElement>
    ) => {

        event.preventDefault();

        if (password.length < 8 || password.length > 25) {
            toast.error("Password must contain 8 to 25 characters.");
            return;
        }

        const formData = new FormData();

        formData.append("fullName", fullName.trim());
        formData.append("email", email.trim());
        formData.append("password", password);

        if (profileImage) {
            formData.append("profileImage", profileImage);
        }

        try {

            setIsLoading(true);

            await api.post("/auth/register", formData);

            toast.success("Registration successful! Check your email for the OTP.");

            navigate("/verify-email", {
                state: {
                    email: email.trim()
                }
            });

        } catch (error) {

            if (isAxiosError(error)) {

                toast.error(
                    error.response?.data?.message ||
                    error.response?.data ||
                    "Registration failed."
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

            <div className="card shadow-sm p-4" style={{ width: "100%", maxWidth: "450px" }}>

                <h3 className="text-center mb-4">
                    Create an Account
                </h3>

                <form onSubmit={handleRegister}>

                    <div className="mb-3">
                        <label className="form-label">
                            Full Name
                        </label>

                        <input
                            type="text"
                            className="form-control"
                            value={fullName}
                            onChange={e => setFullName(e.target.value)}
                            maxLength={50}
                            required
                        />
                    </div>

                    <div className="mb-3">
                        <label className="form-label">
                            Email
                        </label>

                        <input
                            type="email"
                            className="form-control"
                            value={email}
                            onChange={e => setEmail(e.target.value)}
                            maxLength={255}
                            required
                        />
                    </div>

                    <div className="mb-3">
                        <label className="form-label">
                            Password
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
                            Profile Image
                        </label>

                        <input
                            type="file"
                            className="form-control"
                            accept="image/*"
                            onChange={e =>
                                setProfileImage(
                                    e.target.files?.[0] ?? null
                                )
                            }
                        />
                    </div>

                    <button
                        type="submit"
                        className="btn btn-primary w-100"
                        disabled={isLoading}
                    >
                        {isLoading ? "Registering..." : "Register"}
                    </button>

                </form>

                <p className="text-center mt-3 mb-0">
                    Already have an account?{" "}
                    <Link to="/login">Login</Link>
                </p>

            </div>

        </div>
    );
}