package com.soundspring.soundspring.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArtistRequest(

        @NotBlank(message = "{validation.NotBlank}")
        @Size(max = 150, message = "{validation.Size}")
        String name,

        @NotBlank(message = "{validation.NotBlank}")
        @Size(max = 2000, message = "{validation.Size}")
        String biography,

        @NotBlank(message = "{validation.NotBlank}")
        @Size(max = 100, message = "{validation.Size}")
        String country

) {}
