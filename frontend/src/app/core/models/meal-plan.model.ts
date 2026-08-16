export type DietType = 'OMNIVORE' | 'VEGETARIAN' | 'VEGAN' | 'PESCATARIAN' | 'KETO' | 'GLUTEN_FREE';
export type MealSlot = 'BREAKFAST' | 'LUNCH' | 'DINNER' | 'SNACK';

export interface MealPlanRequest {
  days: number;
  mealsPerDay: number;
  dietType: DietType;
  calorieTarget?: number | null;
  excludeIngredients: string[];
  prioritizePantry: boolean;
  notes?: string;
}

export interface RecipeIngredient {
  name: string;
  quantity: number;
  unit: string;
  fromPantry: boolean;
}

export interface RecipeSuggestion {
  title: string;
  mealSlot: MealSlot;
  description: string;
  ingredients: RecipeIngredient[];
  steps: string[];
  estimatedCalories: number;
  proteinGrams: number;
  prepMinutes: number;
}

export interface DayPlan {
  dayIndex: number;
  meals: RecipeSuggestion[];
  totalCalories: number;
}

export interface MealPlan {
  id?: number;
  createdAt?: string;
  dietType: DietType;
  days: DayPlan[];
  shoppingListPreview: string[];
}
