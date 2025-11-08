package com.example.clinic.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // Public landing page
    @GetMapping("/")
    public String index() {
        return "index"; // templates/index.html
    }

    // Redirects based on user role
    @GetMapping("/home")
    public String home(Authentication auth, Model model) {
        if (auth != null) {
            if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) {
                return "redirect:/admin/dashboard";
            } else if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_DOCTOR"))) {
                return "redirect:/doctor/dashboard";
            } else if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_PATIENT"))) {
                return "redirect:/patient/dashboard";
            }
        }
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }
}
