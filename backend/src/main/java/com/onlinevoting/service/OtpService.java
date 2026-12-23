package com.onlinevoting.service;

import com.onlinevoting.config.SessionKeys;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

/**
 * Handles 6-digit OTP generation, email delivery (via env-configured SMTP),
 * expiration (default 2 minutes), and max attempts (default 3).
 */
@Service
public class OtpService {

    private static final Logger log = LoggerFactory.getLogger(OtpService.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailUsername;

    @Value("${spring.mail.password:}")
    private String mailPassword;

    @Value("${app.otp.expiry-seconds:120}")
    private long expirySeconds;

    @Value("${app.otp.max-attempts:3}")
    private int maxAttempts;

    public OtpService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public long getExpirySeconds() {
        return expirySeconds;
    }

    /**
     * Generates a fresh 6-digit OTP, stores it in the session with 2-min expiry and 0 attempts,
     * and attempts to send it via email. Returns true if email sent successfully, false otherwise.
     */
    public boolean generateAndSendOtp(HttpSession session, String recipientEmail, String voterName) {
        String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
        long expiresAt = System.currentTimeMillis() + (expirySeconds * 1000L);

        session.setAttribute(SessionKeys.OTP_CODE, otp);
        session.setAttribute(SessionKeys.OTP_EXPIRES_AT, expiresAt);
        session.setAttribute(SessionKeys.OTP_ATTEMPTS, 0);
        session.setAttribute(SessionKeys.OTP_VERIFIED, Boolean.FALSE);

        if (mailUsername == null || mailUsername.isBlank()
                || mailPassword == null || mailPassword.isBlank()) {
            log.warn("MAIL_USERNAME or MAIL_PASSWORD is not configured. OTP email could not be sent for voter.");
            session.setAttribute(SessionKeys.OTP_MAIL_WARNING,
                    "Email service is not configured (set MAIL_USERNAME and MAIL_PASSWORD).");
            return false;
        }

        if (recipientEmail == null || recipientEmail.isBlank()) {
            log.warn("Voter has no email address on file. OTP email could not be sent.");
            session.setAttribute(SessionKeys.OTP_MAIL_WARNING,
                    "No email address found for your account.");
            return false;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(mailUsername);
            message.setTo(recipientEmail);
            message.setSubject("Online Voting System - Your Login OTP");
            message.setText("Hello " + (voterName != null ? voterName : "Voter") + ",\n\n"
                    + "Your One-Time Password (OTP) is: " + otp + "\n\n"
                    + "This OTP expires in " + (expirySeconds / 60) + " minutes.\n"
                    + "Maximum attempts allowed: " + maxAttempts + ".\n\n"
                    + "If you did not request this, please ignore this email.");
            mailSender.send(message);
            session.removeAttribute(SessionKeys.OTP_MAIL_WARNING);
            log.info("OTP email sent successfully to {}", recipientEmail);
            return true;
        } catch (Exception ex) {
            log.error("Failed to send OTP email to {}: {}", recipientEmail, ex.getMessage());
            session.setAttribute(SessionKeys.OTP_MAIL_WARNING,
                    "Could not send OTP email. Please check mail settings and try Resend OTP.");
            return false;
        }
    }

    public enum VerifyResult {
        SUCCESS,
        INVALID,
        EXPIRED,
        MAX_ATTEMPTS_REACHED,
        NO_OTP_ACTIVE
    }

    /**
     * Verifies the submitted OTP against the session state.
     */
    public VerifyResult verifyOtp(HttpSession session, String submittedOtp) {
        String storedOtp = (String) session.getAttribute(SessionKeys.OTP_CODE);
        Long expiresAt = (Long) session.getAttribute(SessionKeys.OTP_EXPIRES_AT);
        Integer attempts = (Integer) session.getAttribute(SessionKeys.OTP_ATTEMPTS);

        if (storedOtp == null || expiresAt == null) {
            return VerifyResult.NO_OTP_ACTIVE;
        }

        if (attempts == null) {
            attempts = 0;
        }

        if (System.currentTimeMillis() > expiresAt) {
            clearOtp(session);
            return VerifyResult.EXPIRED;
        }

        if (attempts >= maxAttempts) {
            clearOtp(session);
            return VerifyResult.MAX_ATTEMPTS_REACHED;
        }

        String trimmed = submittedOtp == null ? "" : submittedOtp.trim();
        if (storedOtp.equals(trimmed)) {
            session.setAttribute(SessionKeys.OTP_VERIFIED, Boolean.TRUE);
            clearOtp(session);
            return VerifyResult.SUCCESS;
        }

        attempts++;
        session.setAttribute(SessionKeys.OTP_ATTEMPTS, attempts);
        if (attempts >= maxAttempts) {
            clearOtp(session);
            return VerifyResult.MAX_ATTEMPTS_REACHED;
        }
        return VerifyResult.INVALID;
    }

    public void clearOtp(HttpSession session) {
        session.removeAttribute(SessionKeys.OTP_CODE);
        session.removeAttribute(SessionKeys.OTP_EXPIRES_AT);
        session.removeAttribute(SessionKeys.OTP_ATTEMPTS);
    }
}
