package org.example.backend.ai;

import java.util.List;

public record AiMealPlanResult(
        List<AiDayPlan> days
) {
}
