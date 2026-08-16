package org.example.backend.dto;

public record ShoppingListItemDto(
        String name,
        double quantity,
        String unit,
        boolean haveInPantry
) {
}
