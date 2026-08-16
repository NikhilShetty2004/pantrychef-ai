package org.example.backend.dto;


import org.example.backend.domain.DietType;
import java.time.Instant;
import java.util.List;

public record MealPlanDto(
        Long id,
        Instant createdAt,
        DietType dietType,
        List<DayPlanDto> days,
        List<String> shoppingListPreview
) {
}
