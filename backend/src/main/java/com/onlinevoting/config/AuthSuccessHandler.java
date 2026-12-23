package com.onlinevoting.config;

import com.onlinevoting.entity.Admin;
import com.onlinevoting.entity.Voter;
import com.onlinevoting.repository.AdminRepository;
import com.onlinevoting.repository.VoterRepository;
import com.onlinevoting.service.OtpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

/**
 * After Spring Security authenticates a user:
 * - Admin: populates session and redirects to /admin/dashboard
 * - Voter: populates session, marks otpVerified=false, generates & sends OTP, redirects to /otp
 */
@Component
public class AuthSuccessHandler implements AuthenticationSuccessHandler {

    private final AdminRepository adminRepository;
    private final VoterRepository voterRepository;
    private final OtpService otpService;

    public AuthSuccessHandler(AdminRepository adminRepository,
                              VoterRepository voterRepository,
                              OtpService otpService) {
        this.adminRepository = adminRepository;
        this.voterRepository = voterRepository;
        this.otpService = otpService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        HttpSession session = request.getSession(true);
        String registrationId = authentication.getName();

        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch("ROLE_ADMIN"::equals);

        if (isAdmin) {
            Optional<Admin> adminOpt = adminRepository.findByRegistrationId(registrationId);
            adminOpt.ifPresent(admin -> {
                session.setAttribute(SessionKeys.ADMIN_ID, admin.getAdminId());
                session.setAttribute(SessionKeys.REGISTRATION_ID, admin.getRegistrationId());
                session.setAttribute(SessionKeys.ROLE, "ADMIN");
                session.setAttribute(SessionKeys.OTP_VERIFIED, Boolean.TRUE);
            });
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
            return;
        }

        Optional<Voter> voterOpt = voterRepository.findByRegistrationId(registrationId);
        if (voterOpt.isPresent()) {
            Voter voter = voterOpt.get();
            session.setAttribute(SessionKeys.VOTER_ID, voter.getVoterId());
            session.setAttribute(SessionKeys.REGISTRATION_ID, voter.getRegistrationId());
            session.setAttribute(SessionKeys.VOTER_NAME, voter.getFullName());
            session.setAttribute(SessionKeys.VOTER_EMAIL, voter.getEmail());
            session.setAttribute(SessionKeys.ROLE, "VOTER");
            session.setAttribute(SessionKeys.OTP_VERIFIED, Boolean.FALSE);

            otpService.generateAndSendOtp(session, voter.getEmail(), voter.getFullName());
            response.sendRedirect(request.getContextPath() + "/otp");
        } else {
            response.sendRedirect(request.getContextPath() + "/login?error=true");
        }
    }
}
