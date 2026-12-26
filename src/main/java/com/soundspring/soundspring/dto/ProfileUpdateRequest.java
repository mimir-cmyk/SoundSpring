package com.soundspring.soundspring.dto;

import jakarta.validation.constraints.*;

public record ProfileUpdateRequest(
        @NotBlank(message = "{validation.NotBlank}")
        @Email(message = "{validation.Email}")
        @Size(max = 150, message = "{validation.Size}")
        String email
) {}