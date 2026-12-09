package com.example.FitnessTacker.wellness;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NutritionRequest(
        @NotBlank(message = "Food name is required")
        @Size(max = 120, message = "Food name must be 120 characters or fewer")
        String foodName,
        @NotNull @DecimalMin("0") @Max(20000) Integer calories,
        @NotNull @DecimalMin("0") @jakarta.validation.constraints.DecimalMax("1000") Double proteinGrams,
        @NotNull @DecimalMin("0") @jakarta.validation.constraints.DecimalMax("2000") Double carbsGrams,
        @NotNull @DecimalMin("0") @jakarta.validation.constraints.DecimalMax("1000") Double fatGrams
) {}
