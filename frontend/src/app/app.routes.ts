import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: 'planner', pathMatch: 'full' },
  {
    path: 'pantry',
    loadComponent: () => import('./features/pantry/pantry').then((m) => m.Pantry)
  },
  {
    path: 'planner',
    loadComponent: () => import('./features/planner/planner').then((m) => m.Planner)
  },
  {
    path: 'assistant',
    loadComponent: () => import('./features/assistant/assistant').then((m) => m.Assistant)
  },
  {
    path: 'shopping-list',
    loadComponent: () => import('./features/shopping-list/shopping-list').then((m) => m.ShoppingList)
  },
  { path: '**', redirectTo: 'planner' }
];
