package com.onlinevoting.config;

/**
 * Shared HTTP session attribute names used across all controllers and interceptors.
 */
public final class SessionKeys {

    private SessionKeys() {}

    public static final String ADMIN_ID = "adminId";
    public static final String VOTER_ID = "voterId";
    public static final String REGISTRATION_ID = "registrationId";
    public static final String VOTER_NAME = "voterName";
    public static final String VOTER_EMAIL = "voterEmail";
    public static final String ROLE = "role";

    public static final String OTP_VERIFIED = "otpVerified";
    public static final String OTP_CODE = "otpCode";
    public static final String OTP_EXPIRES_AT = "otpExpiresAt";
    public static final String OTP_ATTEMPTS = "otpAttempts";
    public static final String OTP_MAIL_WARNING = "otpMailWarning";
}
