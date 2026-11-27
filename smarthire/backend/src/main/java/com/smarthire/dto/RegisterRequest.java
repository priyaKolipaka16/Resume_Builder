package com.smarthire.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank(message = "Full name is required.") @Size(max = 100, message = "Full name must be 100 characters or fewer.") String fullName,
        @NotBlank(message = "Email is required.") @Email(message = "Enter a valid email address.") @Size(max = 254, message = "Email is too long.") String email,
        @NotBlank(message = "Phone number is required.") @Pattern(regexp = "^\\+[1-9]\\d{7,14}$", message = "Enter the phone number in international format, for example +919876543210.") String phone,
        @NotBlank(message = "Password is required.")
        @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters.")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$", message = "Password must contain at least one letter and one number.") String password
) {}
