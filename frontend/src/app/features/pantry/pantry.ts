import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { LowerCasePipe } from '@angular/common';
import { PantryService } from '../../core/services/pantry.service';
import { PantryItem, PantryUnit } from '../../core/models/pantry-item.model';

const UNITS: PantryUnit[] = ['G', 'KG', 'ML', 'L', 'PIECE', 'CUP', 'TBSP', 'TSP'];
const CATEGORIES = ['Produce', 'Grains', 'Protein', 'Dairy', 'Spices', 'Canned', 'Other'];

@Component({
  selector: 'app-pantry',
  imports: [FormsModule, LowerCasePipe],
  templateUrl: './pantry.html',
  styleUrl: './pantry.scss'
})
export class Pantry implements OnInit {
  private readonly pantryService = inject(PantryService);

  readonly items = this.pantryService.items;
  readonly loading = this.pantryService.loading;
  readonly units = UNITS;
  readonly categories = CATEGORIES;

  readonly draft = signal<PantryItem>(this.emptyDraft());
  readonly filterCategory = signal<string>('All');

  ngOnInit(): void {
    this.pantryService.load();
  }

  filteredItems() {
    const cat = this.filterCategory();
    const list = this.items();
    return cat === 'All' ? list : list.filter((i) => i.category === cat);
  }

  submit() {
    const item = this.draft();
    if (!item.name.trim() || item.quantity <= 0) return;
    this.pantryService.add({ ...item, name: item.name.trim() });
    this.draft.set(this.emptyDraft());
  }

  remove(id?: number) {
    if (id != null) this.pantryService.remove(id);
  }

  isExpiringSoon(item: PantryItem): boolean {
    if (!item.expiresOn) return false;
    const days = (new Date(item.expiresOn).getTime() - Date.now()) / 86_400_000;
    return days <= 3 && days >= 0;
  }

  isExpired(item: PantryItem): boolean {
    if (!item.expiresOn) return false;
    return new Date(item.expiresOn).getTime() < Date.now();
  }

  private emptyDraft(): PantryItem {
    return { name: '', quantity: 1, unit: 'PIECE', category: 'Produce', expiresOn: null };
  }
}
