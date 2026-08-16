import { Component, inject } from '@angular/core';
import { ShoppingListService } from '../../core/services/shopping-list.service';
import { MealPlanService } from '../../core/services/meal-plan.service';

@Component({
  selector: 'app-shopping-list',
  imports: [],
  templateUrl: './shopping-list.html',
  styleUrl: './shopping-list.scss'
})
export class ShoppingList {
  private readonly shoppingListService = inject(ShoppingListService);
  private readonly mealPlanService = inject(MealPlanService);

  readonly items = this.shoppingListService.items;
  readonly loading = this.shoppingListService.loading;
  readonly plan = this.mealPlanService.current;

  generate() {
    const id = this.plan()?.id;
    if (id != null) this.shoppingListService.generateFromPlan(id);
  }
}
