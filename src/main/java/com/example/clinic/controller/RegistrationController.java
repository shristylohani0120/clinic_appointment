package com.example.clinic.controller;

import com.example.clinic.entity.User;
import com.example.clinic.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class RegistrationController {

    @Autowired
    private UserService userService;

    // ✅ Show Registration Page
    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    // ✅ Handle Registration Submission
    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user, Model model) {
        // Prevent duplicate username or email
        if (userService.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "⚠️ Username already exists!");
            return "register";
        }
        if (userService.existsByEmail(user.getEmail())) {
            model.addAttribute("error", "⚠️ Email already registered!");
            return "register";
        }

        // ✅ Force role to "PATIENT" for public registration
        user.setRole("PATIENT");

        // Save user securely (with encoded password)
        userService.registerUser(user);

        model.addAttribute("success", "✅ Registration successful! Please login.");
        return "register";
    }
}
