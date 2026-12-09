package com.example.FitnessTacker.wellness;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record WeightRequest(
        @NotNull(message = "Weight is required")
        @DecimalMin(value = "20.0", message = "Weight must be at least 20 kg")
        @DecimalMax(value = "400.0", message = "Weight must be at most 400 kg")
        Double weightKg,
        @Size(max = 500, message = "Notes must be 500 characters or fewer")
        String notes
) {}
