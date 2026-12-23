package com.onlinevoting.controller;

import com.onlinevoting.config.SessionKeys;
import com.onlinevoting.service.OtpService;
import com.onlinevoting.service.OtpService.VerifyResult;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/otp")
public class OtpController {

    private final OtpService otpService;

    public OtpController(OtpService otpService) {
        this.otpService = otpService;
    }

    @GetMapping
    public String otpPage(
            HttpSession session,
            @RequestParam(value = "required", required = false) String required,
            @RequestParam(value = "resent", required = false) String resent,
            @RequestParam(value = "error", required = false) String error,
            Model model) {

        Boolean verified = (Boolean) session.getAttribute(SessionKeys.OTP_VERIFIED);
        if (Boolean.TRUE.equals(verified)) {
            return "redirect:/voter/dashboard";
        }

        String email = (String) session.getAttribute(SessionKeys.VOTER_EMAIL);
        Integer attempts = (Integer) session.getAttribute(SessionKeys.OTP_ATTEMPTS);
        int attemptsUsed = attempts != null ? attempts : 0;
        int maxAttempts = otpService.getMaxAttempts();
        int remainingAttempts = Math.max(0, maxAttempts - attemptsUsed);

        Long expiresAt = (Long) session.getAttribute(SessionKeys.OTP_EXPIRES_AT);
        long remainingSeconds = 0L;
        if (expiresAt != null) {
            long diffMs = expiresAt - System.currentTimeMillis();
            remainingSeconds = diffMs > 0 ? diffMs / 1000L : 0L;
        }

        String mailWarning = (String) session.getAttribute(SessionKeys.OTP_MAIL_WARNING);

        model.addAttribute("email", maskEmail(email));
        model.addAttribute("attemptsUsed", attemptsUsed);
        model.addAttribute("maxAttempts", maxAttempts);
        model.addAttribute("remainingAttempts", remainingAttempts);
        model.addAttribute("remainingSeconds", remainingSeconds);
        model.addAttribute("mailWarning", mailWarning);
        model.addAttribute("required", required != null);
        model.addAttribute("resent", resent != null);
        model.addAttribute("error", error);

        return "otp";
    }

    @PostMapping("/verify")
    public String verifyOtp(
            @RequestParam(value = "otp", required = false) String otp,
            HttpSession session) {

        VerifyResult result = otpService.verifyOtp(session, otp);
        return switch (result) {
            case SUCCESS -> "redirect:/voter/dashboard";
            case INVALID -> "redirect:/otp?error=invalid";
            case EXPIRED -> "redirect:/otp?error=expired";
            case MAX_ATTEMPTS_REACHED -> "redirect:/otp?error=max_attempts";
            case NO_OTP_ACTIVE -> "redirect:/otp?error=none";
        };
    }

    @PostMapping("/resend")
    public String resendOtp(HttpSession session) {
        String email = (String) session.getAttribute(SessionKeys.VOTER_EMAIL);
        String name = (String) session.getAttribute(SessionKeys.VOTER_NAME);

        boolean sent = otpService.generateAndSendOtp(session, email, name);
        return sent ? "redirect:/otp?resent=true" : "redirect:/otp?error=mail_failed";
    }

    private String maskEmail(String email) {
        if (email == null || email.isBlank()) {
            return "your registered email address";
        }
        int atIndex = email.indexOf('@');
        if (atIndex <= 0) {
            return email;
        }
        String local = email.substring(0, atIndex);
        String domain = email.substring(atIndex);
        int visibleChars = Math.min(2, local.length());
        return local.substring(0, visibleChars) + "***" + domain;
    }
}
