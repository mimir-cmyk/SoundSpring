package com.soundspring.soundspring.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record AlbumRequest(
        @NotBlank(message = "Album title is required")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,

        @NotNull(message = "Release year is required")
        @Min(value = 1900, message = "Release year must be 1900 or later")
        @Max(value = 2100, message = "Release year must be 2100 or earlier")
        Integer releaseYear,

        @NotNull(message = "Artist id is required")
        Long artistId,

        Set<Long> genreIds
) {}