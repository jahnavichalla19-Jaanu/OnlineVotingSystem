package com.onlinevoting.security;

import com.onlinevoting.entity.Admin;
import com.onlinevoting.entity.Voter;
import com.onlinevoting.repository.AdminRepository;
import com.onlinevoting.repository.VoterRepository;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.Optional;

/**
 * Authenticates both Admin and Voter accounts by registration_id using BCrypt.
 * If an older legacy account still has a plain-text password in MySQL,
 * it verifies it in constant time and IMMEDIATELY upgrades it to BCrypt in the database.
 */
@Component
public class UpgradingAuthenticationProvider implements AuthenticationProvider {

    private final AdminRepository adminRepository;
    private final VoterRepository voterRepository;
    private final PasswordEncoder passwordEncoder;

    public UpgradingAuthenticationProvider(AdminRepository adminRepository,
                                           VoterRepository voterRepository,
                                           PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.voterRepository = voterRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String registrationId = authentication.getName() == null ? "" : authentication.getName().trim();
        String rawPassword = authentication.getCredentials() == null ? "" : authentication.getCredentials().toString();

        if (registrationId.isEmpty() || rawPassword.isEmpty()) {
            throw new BadCredentialsException("Invalid Registration ID or password.");
        }

        // 1. Check admin table first
        Optional<Admin> adminOpt = adminRepository.findByRegistrationId(registrationId);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            if (verifyAndUpgrade(rawPassword, admin.getPassword(), hash -> {
                admin.setPassword(hash);
                adminRepository.save(admin);
            })) {
                return new UsernamePasswordAuthenticationToken(
                        registrationId,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                );
            }
            throw new BadCredentialsException("Invalid Registration ID or password.");
        }

        // 2. Check voters table
        Optional<Voter> voterOpt = voterRepository.findByRegistrationId(registrationId);
        if (voterOpt.isPresent()) {
            Voter voter = voterOpt.get();
            if (verifyAndUpgrade(rawPassword, voter.getPassword(), hash -> {
                voter.setPassword(hash);
                voterRepository.save(voter);
            })) {
                return new UsernamePasswordAuthenticationToken(
                        registrationId,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_VOTER"))
                );
            }
            throw new BadCredentialsException("Invalid Registration ID or password.");
        }

        throw new BadCredentialsException("Invalid Registration ID or password.");
    }

    private boolean verifyAndUpgrade(String rawPassword, String storedPassword,
                                     java.util.function.Consumer<String> onUpgrade) {
        if (storedPassword == null || storedPassword.isBlank()) {
            return false;
        }
        if (isBcryptHash(storedPassword)) {
            return passwordEncoder.matches(rawPassword, storedPassword);
        }
        // Legacy plain-text match (constant-time) -> auto-upgrade to BCrypt
        boolean matches = MessageDigest.isEqual(
                storedPassword.getBytes(StandardCharsets.UTF_8),
                rawPassword.getBytes(StandardCharsets.UTF_8)
        );
        if (matches) {
            onUpgrade.accept(passwordEncoder.encode(rawPassword));
        }
        return matches;
    }

    private boolean isBcryptHash(String value) {
        return value.startsWith("$2a$") || value.startsWith("$2b$") || value.startsWith("$2y$");
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
