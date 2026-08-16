package org.example.backend.ai;

import org.example.backend.domain.PantryItem;
import org.example.backend.dto.MealPlanRequestDto;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class MealPlanAiService {

    private final ChatClient chatClient;

    public MealPlanAiService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public AiMealPlanResult generate(MealPlanRequestDto request, List<PantryItem> pantry) {
        String pantryList = pantry.isEmpty()
                ? "(pantry is currently empty)"
                : pantry.stream()
                .map(p -> "- %s: %s %s (%s)".formatted(p.getName(), p.getQuantity(), p.getUnit(), p.getCategory()))
                .collect(Collectors.joining("\n"));

        String exclusions = (request.excludeIngredients() == null || request.excludeIngredients().isEmpty())
                ? "none"
                : String.join(", ", request.excludeIngredients());

        String prompt = """
                Build a %d-day meal plan with %d meals per day for a %s diet.

                Here is what's currently in the user's pantry:
                %s

                Hard constraints:
                - Never use any of these excluded ingredients: %s
                - Every meal must be realistic to cook at home with common kitchen equipment.
                - %s
                - Daily calorie target (approximate, do your best): %s
                - Extra notes from the user: %s

                For every ingredient in every recipe, include its name, a numeric quantity, and a unit
                (grams, ml, piece, cup, tbsp, or tsp). Keep step lists to 3-6 concise steps.
                Assign each meal a mealSlot of BREAKFAST, LUNCH, DINNER, or SNACK appropriate to its
                position in the day. Return exactly %d day entries.
                """.formatted(
                request.days(),
                request.mealsPerDay(),
                request.dietType(),
                pantryList,
                exclusions,
                request.prioritizePantry()
                        ? "Strongly prefer recipes that use up pantry items already on hand before assuming new ingredients."
                        : "Balance pantry usage with variety; new ingredients are fine.",
                request.calorieTarget() != null ? request.calorieTarget() + " kcal" : "no specific target",
                (request.notes() == null || request.notes().isBlank()) ? "none" : request.notes(),
                request.days()
        );

        return chatClient.prompt()
                .user(prompt)
                .call()
                .entity(AiMealPlanResult.class);
    }
}
