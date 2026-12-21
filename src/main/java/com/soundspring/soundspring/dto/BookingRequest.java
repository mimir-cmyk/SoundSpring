package com.soundspring.soundspring.dto;

import jakarta.validation.constraints.*;

public record BookingRequest(
        @NotNull(message = "Quantity is required")
        @Min(value = 1, message = "Quantity must be at least 1")
        @Max(value = 20, message = "You can reserve at most 20 tickets at once")
        Integer quantity
) {}