package org.example.backend.dto;


public record RecipeIngredientDto(
        String name,
        double quantity,
        String unit,
        boolean fromPantry
) {
}
