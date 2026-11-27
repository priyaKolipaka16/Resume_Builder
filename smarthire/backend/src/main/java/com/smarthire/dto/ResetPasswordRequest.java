package com.smarthire.dto;

import jakarta.validation.constraints.*;

public record ResetPasswordRequest(
        @NotBlank(message = "Email is required.") String email,
        @NotBlank(message = "Verification code is required.") @Pattern(regexp = "^\\d{6}$", message = "The code is 6 digits.") String code,
        @NotBlank(message = "New password is required.")
        @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "Password must contain at least one letter and one number.") String newPassword
) {}