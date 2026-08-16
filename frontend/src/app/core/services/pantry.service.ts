import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { finalize, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PantryItem } from '../models/pantry-item.model';

@Injectable({ providedIn: 'root' })
export class PantryService {
  private readonly http = inject(HttpClient);
  private readonly base = `${environment.apiUrl}/pantry`;

  readonly items = signal<PantryItem[]>([]);
  readonly loading = signal(false);

  load() {
    this.loading.set(true);
    return this.http.get<PantryItem[]>(this.base).pipe(
      tap((items) => this.items.set(items)),
      finalize(() => this.loading.set(false))
    ).subscribe({ error: () => this.loading.set(false) });
  }

  add(item: PantryItem) {
    return this.http.post<PantryItem>(this.base, item).subscribe((created) => {
      this.items.update((list) => [...list, created]);
    });
  }

  remove(id: number) {
    return this.http.delete<void>(`${this.base}/${id}`).subscribe(() => {
      this.items.update((list) => list.filter((i) => i.id !== id));
    });
  }

  update(item: PantryItem) {
    return this.http.put<PantryItem>(`${this.base}/${item.id}`, item).subscribe((updated) => {
      this.items.update((list) => list.map((i) => (i.id === updated.id ? updated : i)));
    });
  }
}
