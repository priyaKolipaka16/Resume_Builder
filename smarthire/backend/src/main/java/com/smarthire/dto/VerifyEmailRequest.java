package com.smarthire.dto;

import jakarta.validation.constraints.*;

public record VerifyEmailRequest(
        @NotBlank(message = "Email is required.") String email,
        @NotBlank(message = "Verification code is required.") @Pattern(regexp = "^\\d{6}$", message = "The code is 6 digits.") String code
) {}
