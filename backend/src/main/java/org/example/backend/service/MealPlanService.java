package org.example.backend.service;

import org.example.backend.ai.AiDayPlan;
import org.example.backend.ai.AiIngredient;
import org.example.backend.ai.AiMealPlanResult;
import org.example.backend.ai.AiRecipe;
import org.example.backend.ai.MealPlanAiService;
import org.example.backend.domain.MealPlanEntity;
import org.example.backend.domain.MealSlot;
import org.example.backend.domain.PantryItem;
import org.example.backend.dto.DayPlanDto;
import org.example.backend.dto.MealPlanDto;
import org.example.backend.dto.MealPlanRequestDto;
import org.example.backend.dto.RecipeIngredientDto;
import org.example.backend.dto.RecipeSuggestionDto;
import org.example.backend.repository.PantryItemRepository;
import org.example.backend.repository.MealPlanRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class MealPlanService {

    private final MealPlanAiService mealPlanAiService;
    private final PantryItemRepository pantryItemRepository;
    private final MealPlanRepository mealPlanRepository;
    private final JsonMapper jsonMapper;

    public MealPlanService(MealPlanAiService mealPlanAiService,
                           PantryItemRepository pantryItemRepository,
                           MealPlanRepository mealPlanRepository,
                           JsonMapper jsonMapper) {
        this.mealPlanAiService = mealPlanAiService;
        this.pantryItemRepository = pantryItemRepository;
        this.mealPlanRepository = mealPlanRepository;
        this.jsonMapper = jsonMapper;
    }

    public MealPlanDto generate(MealPlanRequestDto request) {
        List<PantryItem> pantry = pantryItemRepository.findAll();
        AiMealPlanResult aiResult = mealPlanAiService.generate(request, pantry);

        List<DayPlanDto> days = mapDays(aiResult, pantry);
        List<String> shoppingPreview = buildShoppingPreview(days);

        MealPlanDto dto = new MealPlanDto(null, Instant.now(), request.dietType(), days, shoppingPreview);
        return persist(dto);
    }

    public List<MealPlanDto> history() {
        return mealPlanRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::fromEntity)
                .toList();
    }

    public MealPlanDto get(Long id) {
        MealPlanEntity entity = mealPlanRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Meal plan " + id + " not found"));
        return fromEntity(entity);
    }

    private List<DayPlanDto> mapDays(AiMealPlanResult aiResult, List<PantryItem> pantry) {
        Set<String> pantryNames = pantry.stream()
                .map(p -> p.getName().toLowerCase())
                .collect(java.util.stream.Collectors.toSet());

        List<AiDayPlan> aiDays = aiResult.days() != null ? aiResult.days() : List.of();
        return java.util.stream.IntStream.range(0, aiDays.size())
                .mapToObj(dayIndex -> {
                    AiDayPlan aiDay = aiDays.get(dayIndex);
                    List<RecipeSuggestionDto> meals = (aiDay.meals() != null ? aiDay.meals() : List.<AiRecipe>of())
                            .stream()
                            .map(recipe -> mapRecipe(recipe, pantryNames))
                            .toList();
                    int totalCalories = meals.stream().mapToInt(RecipeSuggestionDto::estimatedCalories).sum();
                    return new DayPlanDto(dayIndex, meals, totalCalories);
                })
                .toList();
    }

    private RecipeSuggestionDto mapRecipe(AiRecipe recipe, Set<String> pantryNames) {
        List<RecipeIngredientDto> ingredients = (recipe.ingredients() != null ? recipe.ingredients() : List.<AiIngredient>of())
                .stream()
                .map(ing -> new RecipeIngredientDto(
                        ing.name(),
                        ing.quantity(),
                        ing.unit(),
                        matchesPantry(ing.name(), pantryNames)))
                .toList();

        MealSlot slot;
        try {
            slot = MealSlot.valueOf(recipe.mealSlot() == null ? "DINNER" : recipe.mealSlot().toUpperCase());
        } catch (IllegalArgumentException e) {
            slot = MealSlot.DINNER;
        }

        return new RecipeSuggestionDto(
                recipe.title(),
                slot,
                recipe.description(),
                ingredients,
                recipe.steps() != null ? recipe.steps() : List.of(),
                recipe.estimatedCalories(),
                recipe.proteinGrams(),
                recipe.prepMinutes());
    }

    private boolean matchesPantry(String ingredientName, Set<String> pantryNames) {
        if (ingredientName == null) return false;
        String lower = ingredientName.toLowerCase();
        return pantryNames.stream().anyMatch(p -> lower.contains(p) || p.contains(lower));
    }

    private List<String> buildShoppingPreview(List<DayPlanDto> days) {
        Set<String> toBuy = new LinkedHashSet<>();
        for (DayPlanDto day : days) {
            for (RecipeSuggestionDto meal : day.meals()) {
                for (RecipeIngredientDto ing : meal.ingredients()) {
                    if (!ing.fromPantry()) {
                        toBuy.add(ing.name());
                    }
                }
            }
        }
        return List.copyOf(toBuy);
    }

    private MealPlanDto persist(MealPlanDto dto) {
        try {
            String json = jsonMapper.writeValueAsString(dto);
            MealPlanEntity saved = mealPlanRepository.save(
                    new MealPlanEntity(dto.dietType(), json, dto.createdAt()));
            return new MealPlanDto(saved.getId(), dto.createdAt(), dto.dietType(), dto.days(), dto.shoppingListPreview());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to persist generated meal plan", e);
        }
    }

    private MealPlanDto fromEntity(MealPlanEntity entity) {
        try {
            MealPlanDto parsed = jsonMapper.readValue(entity.getPlanJson(), MealPlanDto.class);
            return new MealPlanDto(entity.getId(), entity.getCreatedAt(), entity.getDietType(),
                    parsed.days(), parsed.shoppingListPreview());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read stored meal plan " + entity.getId(), e);
        }
    }
}
