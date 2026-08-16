package org.example.backend.dto;


import org.example.backend.domain.MealSlot;
import java.util.List;

public record RecipeSuggestionDto(
        String title,
        MealSlot mealSlot,
        String description,
        List<RecipeIngredientDto> ingredients,
        List<String> steps,
        int estimatedCalories,
        int proteinGrams,
        int prepMinutes
) {
}
