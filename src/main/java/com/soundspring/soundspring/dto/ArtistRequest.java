package com.soundspring.soundspring.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArtistRequest(

        @NotBlank(message = "Artist name is required")
        @Size(max = 150)
        String name,

        @NotBlank(message = "Biography is required")
        @Size(max = 2000)
        String biography,

        @NotBlank(message = "Country is required")
        @Size(max = 100)
        String country

) {}
