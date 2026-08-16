import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MealPlanService } from '../../core/services/meal-plan.service';
import { DietType, MealPlanRequest } from '../../core/models/meal-plan.model';

const DIETS: { value: DietType; label: string }[] = [
  { value: 'OMNIVORE', label: 'Omnivore' },
  { value: 'VEGETARIAN', label: 'Vegetarian' },
  { value: 'VEGAN', label: 'Vegan' },
  { value: 'PESCATARIAN', label: 'Pescatarian' },
  { value: 'KETO', label: 'Keto' },
  { value: 'GLUTEN_FREE', label: 'Gluten-free' }
];

@Component({
  selector: 'app-planner',
  imports: [FormsModule],
  templateUrl: './planner.html',
  styleUrl: './planner.scss'
})
export class Planner {
  private readonly mealPlanService = inject(MealPlanService);

  readonly diets = DIETS;
  readonly plan = this.mealPlanService.current;
  readonly generating = this.mealPlanService.generating;
  readonly error = this.mealPlanService.error;

  readonly emailing = this.mealPlanService.emailing;
  readonly emailError = this.mealPlanService.emailError;
  readonly emailSentTo = this.mealPlanService.emailSentTo;
  readonly emailInput = signal('');

  readonly request = signal<MealPlanRequest>({
    days: 3,
    mealsPerDay: 3,
    dietType: 'OMNIVORE',
    calorieTarget: 2000,
    excludeIngredients: [],
    prioritizePantry: true,
    notes: ''
  });

  readonly excludeInput = signal('');
  readonly activeDay = signal(0);

  addExclusion() {
    const val = this.excludeInput().trim();
    if (!val) return;
    this.request.update((r) => ({ ...r, excludeIngredients: [...r.excludeIngredients, val] }));
    this.excludeInput.set('');
  }

  removeExclusion(item: string) {
    this.request.update((r) => ({
      ...r,
      excludeIngredients: r.excludeIngredients.filter((i) => i !== item)
    }));
  }

  generate() {
    this.mealPlanService.generate(this.request());
    this.activeDay.set(0);
  }

  selectDay(i: number) {
    this.activeDay.set(i);
  }

  sendEmail() {
    const planId = this.plan()?.id;
    const email = this.emailInput().trim();
    if (planId == null || !email) return;
    this.mealPlanService.emailPlan(planId, email);
  }
}
