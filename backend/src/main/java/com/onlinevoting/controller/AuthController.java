package com.onlinevoting.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            @RequestParam(value = "registered", required = false) String registered,
            Model model) {

        model.addAttribute("loginError", error != null);
        model.addAttribute("logoutSuccess", logout != null);
        model.addAttribute("registrationSuccess", registered != null);
        return "login";
    }
}
