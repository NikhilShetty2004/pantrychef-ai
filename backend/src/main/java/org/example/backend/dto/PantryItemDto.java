package org.example.backend.dto;


import org.example.backend.domain.PantryUnit;
import java.time.LocalDate;

public record PantryItemDto(
        Long id,
        String name,
        double quantity,
        PantryUnit unit,
        String category,
        LocalDate expiresOn
) {
}
