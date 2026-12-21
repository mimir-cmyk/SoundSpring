package com.soundspring.soundspring.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ConcertRequest(
        @NotBlank(message = "Title is required") @Size(max = 200) String title,
        @NotBlank(message = "Venue is required") @Size(max = 150) String venue,
        @NotBlank(message = "City is required") @Size(max = 100) String city,

        @NotNull(message = "Concert date is required")
        @Future(message = "Concert date must be in the future")
        LocalDateTime concertDate,

        @NotNull(message = "Ticket price is required")
        @DecimalMin(value = "0.01", message = "Ticket price must be at least 0.01")
        @Digits(integer = 8, fraction = 2, message = "Invalid ticket price format")
        BigDecimal ticketPrice,

        @NotNull(message = "Total capacity is required")
        @Min(value = 1, message = "Capacity must be at least 1")
        Integer totalCapacity,

        @NotNull(message = "Artist id is required")
        Long artistId
) {}