export interface EmailRequest {
    email: string;
}

export interface OtpVerificationRequest {
    email: string;
    otp: string;
}

export interface ResetTokenResponse {
    resetToken: string;
}

export interface PasswordResetConfirmRequest {
    email: string;
    resetToken: string;
    newPassword: string;
}