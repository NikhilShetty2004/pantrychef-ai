import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { ShoppingListItem } from '../models/chat.model';

@Injectable({ providedIn: 'root' })
export class ShoppingListService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/shopping-list`;

  readonly items = signal<ShoppingListItem[]>([]);
  readonly loading = signal(false);

  generateFromPlan(mealPlanId: number) {
    this.loading.set(true);
    this.http.get<ShoppingListItem[]>(`${this.base}/from-plan/${mealPlanId}`).subscribe({
      next: (items) => {
        this.items.set(items);
        this.loading.set(false);
      },
      error: () => this.loading.set(false)
    });
  }
}
