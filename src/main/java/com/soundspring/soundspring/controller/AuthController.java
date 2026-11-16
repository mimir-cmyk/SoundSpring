package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.dto.RegistrationRequest;
import com.soundspring.soundspring.service.UserService;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registrationPage(Model model) {
        model.addAttribute(
                "registrationRequest",
                new RegistrationRequest()
        );
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @Valid @ModelAttribute("registrationRequest")
            RegistrationRequest request,
            BindingResult result) {

        if (result.hasErrors()) {
            return "register";
        }

        try {
            userService.register(request);
        } catch (IllegalArgumentException e) {
            result.reject("registrationError", e.getMessage());
            return "register";
        }

        return "redirect:/login?registered";
    }
}
