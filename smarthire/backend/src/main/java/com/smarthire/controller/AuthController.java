package com.smarthire.controller;

import com.smarthire.dto.*;
import com.smarthire.security.AuthUser;
import com.smarthire.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auth.register(req));
    }

    @PostMapping("/verify-email")
    public MessageResponse verifyEmail(@Valid @RequestBody VerifyEmailRequest req) {
        return auth.verifyEmail(req);
    }

    @PostMapping("/resend-email-otp")
    public MessageResponse resendEmailOtp(@Valid @RequestBody EmailRequest req) {
        return auth.resendEmailOtp(req);
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody EmailRequest req) {
        return auth.forgotPassword(req);
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
        return auth.resetPassword(req);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return auth.login(req);
    }

    @GetMapping("/me")
    public UserDto me(@AuthenticationPrincipal AuthUser user) {
        return auth.me(user.id());
    }

    @PostMapping("/send-phone-otp")
    public MessageResponse sendPhoneOtp(@AuthenticationPrincipal AuthUser user) {
        return auth.sendPhoneOtp(user.id());
    }

    @PostMapping("/verify-phone")
    public UserDto verifyPhone(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody VerifyPhoneRequest req) {
        return auth.verifyPhone(user.id(), req);
    }
}