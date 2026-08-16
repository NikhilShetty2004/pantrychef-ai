package org.example.backend.service;

import org.example.backend.dto.DayPlanDto;
import org.example.backend.dto.MealPlanDto;
import org.example.backend.dto.RecipeIngredientDto;
import org.example.backend.dto.RecipeSuggestionDto;
import org.example.backend.dto.ShoppingListItemDto;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ShoppingListService {

    private final MealPlanService mealPlanService;

    public ShoppingListService(MealPlanService mealPlanService) {
        this.mealPlanService = mealPlanService;
    }

    public List<ShoppingListItemDto> fromPlan(Long mealPlanId) {
        MealPlanDto plan = mealPlanService.get(mealPlanId);

        // Aggregate quantities per (name, unit) pair across every meal in the plan.
        Map<String, ShoppingListItemDto> aggregated = new LinkedHashMap<>();
        for (DayPlanDto day : plan.days()) {
            for (RecipeSuggestionDto meal : day.meals()) {
                for (RecipeIngredientDto ing : meal.ingredients()) {
                    String key = ing.name().toLowerCase() + "|" + ing.unit();
                    aggregated.merge(key,
                            new ShoppingListItemDto(ing.name(), ing.quantity(), ing.unit(), ing.fromPantry()),
                            (existing, incoming) -> new ShoppingListItemDto(
                                    existing.name(),
                                    existing.quantity() + incoming.quantity(),
                                    existing.unit(),
                                    existing.haveInPantry() || incoming.haveInPantry()));
                }
            }
        }
        return List.copyOf(aggregated.values());
    }
}
