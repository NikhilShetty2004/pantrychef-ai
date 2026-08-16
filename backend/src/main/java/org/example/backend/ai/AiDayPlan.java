package org.example.backend.ai;

import java.util.List;

public record AiDayPlan(
        List<AiRecipe> meals
) {
}
