package com.soundspring.soundspring.controller;

import com.soundspring.soundspring.dto.ProfileUpdateRequest;
import com.soundspring.soundspring.service.ProfileService;
import com.soundspring.soundspring.service.ProfileService.ProfileResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping(value = "/api/profile", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Profile", description = "Current authenticated user")
@SecurityRequirement(name = "basicAuth")
public class ProfileApiController {

    private final ProfileService profileService;

    public ProfileApiController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @Operation(summary = "Get the logged-in user's profile")
    @GetMapping
    public ProfileResponse getProfile(Principal principal) {
        return profileService.getProfile(principal.getName());
    }

    @Operation(summary = "Update the logged-in user's email")
    @PutMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ProfileResponse updateProfile(
            @Valid @RequestBody ProfileUpdateRequest request,
            Principal principal) {
        return profileService.updateEmail(principal.getName(), request.email());
    }
}