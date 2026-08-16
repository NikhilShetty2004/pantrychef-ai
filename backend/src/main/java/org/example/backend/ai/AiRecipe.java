package org.example.backend.ai;

import java.util.List;

public record AiRecipe(
        String title,
        String mealSlot,
        String description,
        List<AiIngredient> ingredients,
        List<String> steps,
        int estimatedCalories,
        int proteinGrams,
        int prepMinutes
) {
}
