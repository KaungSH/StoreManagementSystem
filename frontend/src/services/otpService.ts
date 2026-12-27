import api from "./api";

import type {
    EmailRequest,
    OtpVerificationRequest,
    ResetTokenResponse,
    PasswordResetConfirmRequest
} from "../types/otp";

const otpService = {

    // Registration email verification
    verifyRegistrationOtp: async (
        data: OtpVerificationRequest
    ) => {
        const response = await api.post(
            "/auth/verify-email",
            data
        );

        return response.data;
    },

    // Resend registration OTP
    resendRegistrationOtp: async (
        data: EmailRequest
    ) => {
        const response = await api.post(
            "/auth/resend-registration-otp",
            data
        );

        return response.data;
    },

    // Request password reset OTP
    requestPasswordReset: async (
        data: EmailRequest
    ) => {
        const response = await api.post(
            "/auth/password-reset/request",
            data
        );

        return response.data;
    },

    // Verify password reset OTP
    verifyPasswordResetOtp: async (
        data: OtpVerificationRequest
    ): Promise<ResetTokenResponse> => {
        const response = await api.post(
            "/auth/password-reset/verify",
            data
        );

        return response.data;
    },

    // Submit new password
    confirmPasswordReset: async (
        data: PasswordResetConfirmRequest
    ) => {
        const response = await api.post(
            "/auth/password-reset/confirm",
            data
        );

        return response.data;
    }

};

export default otpService;