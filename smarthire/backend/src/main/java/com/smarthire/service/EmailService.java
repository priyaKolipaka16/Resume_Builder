package com.smarthire.service;

import com.smarthire.exception.ApiException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final ObjectProvider<JavaMailSender> senderProvider;
    private final String username;
    private final String password;
    private final String from;

    public EmailService(ObjectProvider<JavaMailSender> senderProvider,
                        @Value("${spring.mail.username:}") String username,
                        @Value("${spring.mail.password:}") String password,
                        @Value("${app.mail.from:}") String from) {
        this.senderProvider = senderProvider;
        this.username = username;
        this.password = password;
        this.from = from;
    }

    /** Sends the code, or throws 503. It never pretends the email was sent. The code is never logged. */
    public void sendOtp(String to, String code, int validMinutes, boolean passwordReset) {
        JavaMailSender sender = senderProvider.getIfAvailable();
        if (sender == null || username.isBlank() || password.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Email sending is not configured on the server, so a code cannot be sent.");
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from.isBlank() ? username : from);
            message.setTo(to);
            if (passwordReset) {
                message.setSubject("Reset your SmartHire password");
                message.setText("Your SmartHire password reset code is " + code + ".\n\n"
                        + "It expires in " + validMinutes + " minutes. If you did not ask to reset your password, "
                        + "you can ignore this email and your password will not change.");
            } else {
                message.setSubject("Your SmartHire verification code");
                message.setText("Your SmartHire verification code is " + code + ".\n\n"
                        + "It expires in " + validMinutes + " minutes. If you did not create an account, you can ignore this email.");
            }
            sender.send(message);
        } catch (MailException ex) {
            Throwable root = ex;
            while (root.getCause() != null && root.getCause() != root) root = root.getCause();
            log.warn("Email could not be sent: {} (cause: {}: {})",
                    ex.getClass().getSimpleName(), root.getClass().getSimpleName(), root.getMessage());
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "We could not send the email. Please try again in a few minutes.");
        }
    }
}