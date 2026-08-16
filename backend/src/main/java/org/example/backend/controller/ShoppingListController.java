package org.example.backend.controller;

import org.example.backend.dto.ShoppingListItemDto;
import org.example.backend.service.ShoppingListService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/shopping-list")
public class ShoppingListController {

    private final ShoppingListService shoppingListService;

    public ShoppingListController(ShoppingListService shoppingListService) {
        this.shoppingListService = shoppingListService;
    }

    @GetMapping("/from-plan/{mealPlanId}")
    public List<ShoppingListItemDto> fromPlan(@PathVariable Long mealPlanId) {
        return shoppingListService.fromPlan(mealPlanId);
    }
}
