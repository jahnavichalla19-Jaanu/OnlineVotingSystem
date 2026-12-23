package com.onlinevoting.config;

import com.onlinevoting.security.UpgradingAuthenticationProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   UpgradingAuthenticationProvider authProvider,
                                                   AuthSuccessHandler authSuccessHandler) throws Exception {
        http
            .authenticationProvider(authProvider)
            .authorizeHttpRequests(auth -> auth
                // Public pages & static assets
                .requestMatchers(
                    "/",
                    "/index",
                    "/register",
                    "/login",
                    "/elections",
                    "/results",
                    "/results/**",
                    "/css/**",
                    "/images/**",
                    "/candidatePhotos/**",
                    "/partySymbols/**",
                    "/voterPhotos/**",
                    "/uploads/**",
                    "/india.jpg",
                    "/favicon.ico",
                    "/error"
                ).permitAll()
                // Admin-only routes
                .requestMatchers("/admin/**").hasRole("ADMIN")
                // Voter-only routes (OTP check enforced by OtpVerificationInterceptor for /voter, /vote, /face)
                .requestMatchers("/otp/**", "/voter/**", "/vote/**", "/face/**").hasRole("VOTER")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("registrationId")
                .passwordParameter("password")
                .successHandler(authSuccessHandler)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}
