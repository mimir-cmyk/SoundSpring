package com.soundspring.soundspring.dto;

import jakarta.validation.constraints.*;

public record ProfileUpdateRequest(
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        @Size(max = 150)
        String email
) {}