package com.soundspring.soundspring.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record AlbumRequest(
        @NotBlank(message = "{validation.NotBlank}")
        @Size(max = 200, message = "{validation.Size}")
        String title,

        @NotNull(message = "{validation.NotNull}")
        @Min(value = 1900, message = "{validation.Min}")
        @Max(value = 2100, message = "{validation.Max}")
        Integer releaseYear,

        @NotNull(message = "{validation.NotNull}")
        Long artistId,

        Set<Long> genreIds
) {}