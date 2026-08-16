package org.example.backend.controller;

import org.example.backend.dto.EmailMealPlanRequestDto;
import org.example.backend.dto.MealPlanDto;
import org.example.backend.dto.MealPlanRequestDto;
import org.example.backend.email.MealPlanEmailService;
import org.example.backend.service.MealPlanService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/meal-plans")
public class MealPlanController {

    private final MealPlanService mealPlanService;
    private final MealPlanEmailService mealPlanEmailService;

    public MealPlanController(MealPlanService mealPlanService, MealPlanEmailService mealPlanEmailService) {
        this.mealPlanService = mealPlanService;
        this.mealPlanEmailService = mealPlanEmailService;
    }

    @PostMapping("/generate")
    public MealPlanDto generate(@Valid @RequestBody MealPlanRequestDto request) {
        return mealPlanService.generate(request);
    }

    @GetMapping
    public List<MealPlanDto> history() {
        return mealPlanService.history();
    }

    @GetMapping("/{id}")
    public MealPlanDto get(@PathVariable Long id) {
        return mealPlanService.get(id);
    }

    @PostMapping("/{id}/email")
    public ResponseEntity<Map<String, String>> email(@PathVariable Long id,
                                                     @Valid @RequestBody EmailMealPlanRequestDto request) {
        MealPlanDto plan = mealPlanService.get(id);
        mealPlanEmailService.sendMealPlan(request.email(), plan);
        return ResponseEntity.ok(Map.of("message", "Sent to " + request.email()));
    }
}
