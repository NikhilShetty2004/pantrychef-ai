package org.example.backend.dto;

import java.util.List;

public record DayPlanDto(
        int dayIndex,
        List<RecipeSuggestionDto> meals,
        int totalCalories
) {
}
