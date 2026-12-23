package com.onlinevoting.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Blocks any voter from accessing /voter/**, /vote/**, or /face/**
 * until they have completed OTP verification in the current session.
 */
@Component
public class OtpVerificationInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }

        String role = (String) session.getAttribute(SessionKeys.ROLE);
        if ("ADMIN".equals(role)) {
            return true;
        }

        Boolean otpVerified = (Boolean) session.getAttribute(SessionKeys.OTP_VERIFIED);
        if (Boolean.TRUE.equals(otpVerified)) {
            return true;
        }

        response.sendRedirect(request.getContextPath() + "/otp?required=true");
        return false;
    }
}
