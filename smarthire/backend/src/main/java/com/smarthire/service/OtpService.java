package com.smarthire.service;

import com.smarthire.entity.OtpToken;
import com.smarthire.entity.User;
import com.smarthire.exception.ApiException;
import com.smarthire.repository.OtpTokenRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

/** Email one-time codes (account verification and password reset). Codes are random, hashed at rest, expire, and lock after too many wrong attempts. */
@Service
public class OtpService {
    public static final String EMAIL = "EMAIL";
    public static final String RESET = "RESET";

    private final OtpTokenRepository tokens;
    private final PasswordEncoder encoder;
    private final EmailService emailService;
    private final int expiryMinutes;
    private final int maxAttempts;
    private final int cooldownSeconds;
    private final SecureRandom random = new SecureRandom();

    public OtpService(OtpTokenRepository tokens, PasswordEncoder encoder, EmailService emailService,
                      @Value("${app.otp.expiry-minutes}") int expiryMinutes,
                      @Value("${app.otp.max-attempts}") int maxAttempts,
                      @Value("${app.otp.resend-cooldown-seconds}") int cooldownSeconds) {
        this.tokens = tokens;
        this.encoder = encoder;
        this.emailService = emailService;
        this.expiryMinutes = expiryMinutes;
        this.maxAttempts = maxAttempts;
        this.cooldownSeconds = cooldownSeconds;
    }

    @Transactional
    public void sendEmailOtp(User user) {
        issue(user, EMAIL, false);
    }

    @Transactional
    public void sendResetOtp(User user) {
        issue(user, RESET, true);
    }

    /** Wrong attempts must be saved even though an exception is thrown, hence noRollbackFor. */
    @Transactional(noRollbackFor = ApiException.class)
    public void verifyEmailOtp(User user, String code) {
        verify(user, EMAIL, code);
    }

    @Transactional(noRollbackFor = ApiException.class)
    public void verifyResetOtp(User user, String code) {
        verify(user, RESET, code);
    }

    private void issue(User user, String channel, boolean passwordReset) {
        Instant now = Instant.now();
        tokens.findFirstByUserIdAndChannelOrderByCreatedAtDesc(user.getId(), channel).ifPresent(last -> {
            Instant allowedAt = last.getCreatedAt().plusSeconds(cooldownSeconds);
            if (allowedAt.isAfter(now)) {
                long wait = Math.max(1, Duration.between(now, allowedAt).getSeconds());
                throw new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                        "Please wait " + wait + " seconds before requesting another code.");
            }
            last.setConsumed(true);
            tokens.save(last);
        });

        String code = String.format("%06d", random.nextInt(1_000_000));
        OtpToken token = new OtpToken();
        token.setUserId(user.getId());
        token.setChannel(channel);
        token.setCodeHash(encoder.encode(code));
        token.setExpiresAt(now.plus(expiryMinutes, ChronoUnit.MINUTES));
        tokens.save(token);

        // If sending fails this throws and the whole transaction (including the token) rolls back.
        emailService.sendOtp(user.getEmail(), code, expiryMinutes, passwordReset);
    }

    private void verify(User user, String channel, String code) {
        OtpToken token = tokens.findFirstByUserIdAndChannelOrderByCreatedAtDesc(user.getId(), channel)
                .filter(t -> !t.isConsumed())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "There is no active code. Request a new one."));
        if (token.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This code has expired. Request a new one.");
        }
        if (token.getAttempts() >= maxAttempts) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many incorrect attempts. Request a new code.");
        }
        if (!encoder.matches(code, token.getCodeHash())) {
            token.setAttempts(token.getAttempts() + 1);
            tokens.save(token);
            throw new ApiException(HttpStatus.BAD_REQUEST, "That code is incorrect.");
        }
        token.setConsumed(true);
        tokens.save(token);
    }
}