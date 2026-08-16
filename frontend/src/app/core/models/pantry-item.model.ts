export type PantryUnit = 'G' | 'KG' | 'ML' | 'L' | 'PIECE' | 'CUP' | 'TBSP' | 'TSP';

export interface PantryItem {
  id?: number;
  name: string;
  quantity: number;
  unit: PantryUnit;
  category: string;
  expiresOn?: string | null;
}
