import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { finalize, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { MealPlan, MealPlanRequest } from '../models/meal-plan.model';

@Injectable({ providedIn: 'root' })
export class MealPlanService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/meal-plans`;

  readonly current = signal<MealPlan | null>(null);
  readonly generating = signal(false);
  readonly error = signal<string | null>(null);
  readonly history = signal<MealPlan[]>([]);

  readonly emailing = signal(false);
  readonly emailError = signal<string | null>(null);
  readonly emailSentTo = signal<string | null>(null);

  generate(request: MealPlanRequest) {
    this.generating.set(true);
    this.error.set(null);
    return this.http.post<MealPlan>(`${this.base}/generate`, request).pipe(
      tap((plan) => this.current.set(plan)),
      finalize(() => this.generating.set(false))
    ).subscribe({
      error: (err) => this.error.set(err?.error?.message ?? 'The AI could not generate a plan. Try again.')
    });
  }

  emailPlan(mealPlanId: number, email: string) {
    this.emailing.set(true);
    this.emailError.set(null);
    this.emailSentTo.set(null);
    return this.http.post<{ message: string }>(`${this.base}/${mealPlanId}/email`, { email }).pipe(
      finalize(() => this.emailing.set(false))
    ).subscribe({
      next: () => this.emailSentTo.set(email),
      error: (err) => this.emailError.set(err?.error?.message ?? 'Could not send the email. Try again.')
    });
  }

  loadHistory() {
    return this.http.get<MealPlan[]>(this.base).subscribe((plans) => this.history.set(plans));
  }
}
