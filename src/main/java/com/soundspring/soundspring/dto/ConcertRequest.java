package com.soundspring.soundspring.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ConcertRequest(
        @NotBlank(message = "{validation.NotBlank}") @Size(max = 200, message = "{validation.Size}") String title,
        @NotBlank(message = "{validation.NotBlank}") @Size(max = 150, message = "{validation.Size}") String venue,
        @NotBlank(message = "{validation.NotBlank}") @Size(max = 100, message = "{validation.Size}") String city,

        @NotNull(message = "{validation.NotNull}")
        @Future(message = "{validation.Future}")
        LocalDateTime concertDate,

        @NotNull(message = "{validation.NotNull}")
        @DecimalMin(value = "0.01", message = "{validation.DecimalMin}")
        @Digits(integer = 8, fraction = 2, message = "{validation.Digits}")
        BigDecimal ticketPrice,

        @NotNull(message = "{validation.NotNull}")
        @Min(value = 1, message = "{validation.Min}")
        Integer totalCapacity,

        @NotNull(message = "{validation.NotNull}")
        Long artistId
) {}