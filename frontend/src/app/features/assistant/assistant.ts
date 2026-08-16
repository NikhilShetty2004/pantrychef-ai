import { Component, ElementRef, ViewChild, afterEveryRender, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ChatService } from '../../core/services/chat.service';

@Component({
  selector: 'app-assistant',
  imports: [FormsModule],
  templateUrl: './assistant.html',
  styleUrl: './assistant.scss'
})
export class Assistant {
  private readonly chatService = inject(ChatService);
  @ViewChild('scrollAnchor') private scrollAnchor?: ElementRef<HTMLDivElement>;

  readonly messages = this.chatService.messages;
  readonly streaming = this.chatService.streaming;
  readonly draft = signal('');

  readonly suggestions = [
    "What can I make tonight with what I've got?",
    'Swap the chicken in tomorrow\u2019s dinner for something vegetarian',
    'I only have 15 minutes to cook — options?'
  ];

  constructor() {
    afterEveryRender(() => {
      this.scrollAnchor?.nativeElement.scrollIntoView({ behavior: 'smooth', block: 'end' });
    });
  }

  send() {
    const text = this.draft();
    if (!text.trim()) return;
    this.draft.set('');
    void this.chatService.send(text);
  }

  useSuggestion(s: string) {
    this.draft.set(s);
    this.send();
  }

  reset() {
    this.chatService.reset();
  }
}
