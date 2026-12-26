package com.soundspring.soundspring.controller;

import org.springframework.context.i18n.LocaleContextHolder;
import com.soundspring.soundspring.config.ApiMessages;
import com.soundspring.soundspring.exception.BusinessException;
import com.soundspring.soundspring.dto.RegistrationRequest;
import com.soundspring.soundspring.service.UserService;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
public class AuthController {

    private final ApiMessages messages;

    private String message(String key) {
        return messages.get(key, LocaleContextHolder.getLocale());
    }

    private final UserService userService;

    public AuthController(UserService userService,
            ApiMessages messages) {
        this.messages = messages;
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
        } catch (BusinessException e) {
            if (e.getStatus().is5xxServerError()) throw e;
            result.reject("registrationError", message(e.getKey()));
            return "register";
        }

        return "redirect:/login?registered";
    }
}
