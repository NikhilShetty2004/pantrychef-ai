package org.example.backend.dto;


import org.example.backend.domain.DietType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record MealPlanRequestDto(
        @Min(1) @Max(7) int days,
        @Min(1) @Max(5) int mealsPerDay,
        @NotNull DietType dietType,
        Integer calorieTarget,
        List<String> excludeIngredients,
        boolean prioritizePantry,
        String notes
) {
}
