package com.onlinevoting.config;

import com.onlinevoting.entity.Admin;
import com.onlinevoting.repository.AdminRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Optionally creates an initial admin account on startup using environment variables:
 * ADMIN_REGISTRATION_ID and ADMIN_PASSWORD.
 * No password is ever hardcoded in source code.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.seed.registration-id:}")
    private String adminRegistrationId;

    @Value("${app.admin.seed.password:}")
    private String adminPassword;

    @Value("${app.admin.seed.full-name:}")
    private String adminFullName;

    @Value("${app.admin.seed.email:}")
    private String adminEmail;

    @Value("${app.admin.seed.mobile:}")
    private String adminMobile;

    public DataInitializer(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (adminRegistrationId == null || adminRegistrationId.isBlank()
                || adminPassword == null || adminPassword.isBlank()) {
            return;
        }

        if (!adminRepository.existsByRegistrationId(adminRegistrationId)) {
            String fullName = (adminFullName != null && !adminFullName.isBlank())
                    ? adminFullName.trim()
                    : adminRegistrationId;
            String email = (adminEmail != null && !adminEmail.isBlank())
                    ? adminEmail.trim()
                    : adminRegistrationId.toLowerCase(java.util.Locale.ROOT) + "@admin.local";
            String mobile = (adminMobile != null && !adminMobile.isBlank())
                    ? adminMobile.trim()
                    : "9" + String.format("%09d", Math.abs(adminRegistrationId.hashCode()) % 1_000_000_000);

            Admin admin = new Admin(adminRegistrationId, fullName, email, mobile, passwordEncoder.encode(adminPassword));
            adminRepository.save(admin);
            log.info("Seeded initial admin account with registrationId={}", adminRegistrationId);
        }
    }
}
