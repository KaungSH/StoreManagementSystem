package com.store.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PasswordResetConfirmRequest(

        @NotBlank
        @Email
        String email,

        @NotBlank
        String resetToken,

        @NotBlank
        @Size(min = 8, max = 25)
        String newPassword

) {}