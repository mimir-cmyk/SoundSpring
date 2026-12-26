package com.soundspring.soundspring.dto;

import jakarta.validation.constraints.*;

public record BookingRequest(
        @NotNull(message = "{validation.NotNull}")
        @Min(value = 1, message = "{validation.Min}")
        @Max(value = 20, message = "{validation.Max}")
        Integer quantity
) {}