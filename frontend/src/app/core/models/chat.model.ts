export type ChatRole = 'user' | 'assistant';

export interface ChatMessage {
  role: ChatRole;
  content: string;
  streaming?: boolean;
}

export interface ShoppingListItem {
  name: string;
  quantity: number;
  unit: string;
  haveInPantry: boolean;
}
