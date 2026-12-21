package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.dto.RegistrationRequest;
import com.soundspring.soundspring.service.ProfileService;
import com.soundspring.soundspring.service.ProfileService.ProfileResponse;
import com.soundspring.soundspring.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/api/auth", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Authentication", description = "Public account registration")
public class AuthApiController {

    private final UserService userService;

    public AuthApiController(UserService userService) {
        this.userService = userService;
    }

    @Operation(summary = "Register a new user",
            description = "Creates a USER account. The password is stored as a BCrypt hash.")
    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ProfileResponse> register(
            @Valid @RequestBody RegistrationRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ProfileService.toResponse(userService.register(request)));
    }
}