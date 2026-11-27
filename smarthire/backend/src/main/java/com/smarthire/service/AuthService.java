package com.smarthire.service;

import com.smarthire.dto.*;
import com.smarthire.entity.User;
import com.smarthire.exception.ApiException;
import com.smarthire.repository.UserRepository;
import com.smarthire.security.JwtService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final OtpService otpService;
    private final PhoneVerificationService phoneService;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwtService,
                       OtpService otpService, PhoneVerificationService phoneService) {
        this.users = users;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.otpService = otpService;
        this.phoneService = phoneService;
    }

    private static String normalise(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public static UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.isEmailVerified(), u.isPhoneVerified());
    }

    public User requireUser(Long id) {
        return users.findById(id).orElseThrow(() ->
                new ApiException(HttpStatus.UNAUTHORIZED, "Your session is no longer valid. Please log in again."));
    }

    /** If the verification email cannot be sent, the account is not created (the transaction rolls back). */
    @Transactional
    public MessageResponse register(RegisterRequest req) {
        String email = normalise(req.email());
        if (users.existsByEmail(email)) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }
        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(email);
        user.setPhone(req.phone().trim());
        user.setPasswordHash(encoder.encode(req.password()));
        try {
            users.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }
        otpService.sendEmailOtp(user);
        return new MessageResponse("Account created. We sent a 6-digit code to " + email + ".");
    }

    @Transactional(noRollbackFor = ApiException.class)
    public MessageResponse verifyEmail(VerifyEmailRequest req) {
        User user = users.findByEmail(normalise(req.email()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "That email and code do not match."));
        if (user.isEmailVerified()) {
            return new MessageResponse("Your email is already verified. You can log in.");
        }
        otpService.verifyEmailOtp(user, req.code());
        user.setEmailVerified(true);
        users.save(user);
        return new MessageResponse("Email verified. You can log in now.");
    }

    @Transactional
    public MessageResponse resendEmailOtp(EmailRequest req) {
        users.findByEmail(normalise(req.email())).ifPresent(user -> {
            if (!user.isEmailVerified()) {
                otpService.sendEmailOtp(user);
            }
        });
        return new MessageResponse("If this email has an account that still needs verification, a new code has been sent.");
    }

    /** Same answer whether or not the email has an account, so account existence is not revealed. */
    @Transactional
    public MessageResponse forgotPassword(EmailRequest req) {
        users.findByEmail(normalise(req.email())).ifPresent(user -> {
            if (user.isEmailVerified()) {
                otpService.sendResetOtp(user);
            }
        });
        return new MessageResponse("If an account exists for this email, we sent a 6-digit code to reset the password.");
    }

    @Transactional(noRollbackFor = ApiException.class)
    public MessageResponse resetPassword(ResetPasswordRequest req) {
        User user = users.findByEmail(normalise(req.email()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "That email and code do not match."));
        otpService.verifyResetOtp(user, req.code());
        user.setPasswordHash(encoder.encode(req.newPassword()));
        users.save(user);
        return new MessageResponse("Password updated. You can log in with your new password.");
    }

    public AuthResponse login(LoginRequest req) {
        User user = users.findByEmail(normalise(req.email())).orElse(null);
        if (user == null || !encoder.matches(req.password(), user.getPasswordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Incorrect email or password.");
        }
        if (!user.isEmailVerified()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Verify your email before logging in. Check your inbox for the 6-digit code.");
        }
        return new AuthResponse(jwtService.generate(user.getId(), user.getEmail()), toDto(user));
    }

    public UserDto me(Long userId) {
        return toDto(requireUser(userId));
    }

    public MessageResponse sendPhoneOtp(Long userId) {
        User user = requireUser(userId);
        if (user.isPhoneVerified()) {
            return new MessageResponse("Your phone number is already verified.");
        }
        phoneService.start(user.getPhone());
        return new MessageResponse("We sent a code by text message to " + maskPhone(user.getPhone()) + ".");
    }

    @Transactional
    public UserDto verifyPhone(Long userId, VerifyPhoneRequest req) {
        User user = requireUser(userId);
        if (!user.isPhoneVerified()) {
            phoneService.check(user.getPhone(), req.code());
            user.setPhoneVerified(true);
            users.save(user);
        }
        return toDto(user);
    }

    private static String maskPhone(String phone) {
        if (phone == null || phone.length() < 6) return "your phone";
        return phone.substring(0, 3) + "******" + phone.substring(phone.length() - 2);
    }
}