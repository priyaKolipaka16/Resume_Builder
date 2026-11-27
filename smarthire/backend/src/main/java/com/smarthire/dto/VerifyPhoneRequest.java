package com.smarthire.dto;

import jakarta.validation.constraints.*;

public record VerifyPhoneRequest(
        @NotBlank(message = "Verification code is required.") @Pattern(regexp = "^\\d{4,10}$", message = "Enter the code from the text message.") String code
) {}
