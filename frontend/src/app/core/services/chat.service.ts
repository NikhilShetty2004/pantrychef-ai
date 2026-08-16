import { Injectable, signal } from '@angular/core';
import { environment } from '../../../environments/environment';
import { ChatMessage } from '../models/chat.model';

@Injectable({ providedIn: 'root' })
export class ChatService {
  private readonly base = `${environment.apiUrl}/chat`;

  readonly messages = signal<ChatMessage[]>([
    {
      role: 'assistant',
      content:
        "Hi, I'm your kitchen assistant. Ask me what to cook tonight, how to use up something in your pantry, or for a swap in a recipe."
    }
  ]);
  readonly streaming = signal(false);

  async send(userText: string): Promise<void> {
    if (!userText.trim() || this.streaming()) return;

    this.messages.update((msgs) => [...msgs, { role: 'user', content: userText }]);
    this.messages.update((msgs) => [...msgs, { role: 'assistant', content: '', streaming: true }]);
    this.streaming.set(true);

    try {
      const response = await fetch(`${this.base}/stream`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ message: userText })
      });

      if (!response.ok || !response.body) {
        throw new Error(`Assistant responded with status ${response.status}`);
      }

      const reader = response.body.getReader();
      const decoder = new TextDecoder();

      while (true) {
        const { value, done } = await reader.read();
        if (done) break;
        const chunk = decoder.decode(value, { stream: true });
        this.appendToLastMessage(this.parseSseChunk(chunk));
      }
    } catch (err) {
      this.appendToLastMessage('\n\n_Sorry, I lost connection to the kitchen. Is the backend running?_');
    } finally {
      this.messages.update((msgs) => {
        const copy = [...msgs];
        const last = copy[copy.length - 1];
        if (last) copy[copy.length - 1] = { ...last, streaming: false };
        return copy;
      });
      this.streaming.set(false);
    }
  }

  /** The backend emits standard `data: <text>\n\n` SSE frames; this concatenates the data payloads in a chunk. */
  private parseSseChunk(rawChunk: string): string {
    return rawChunk
      .split('\n')
      .filter((line) => line.startsWith('data:'))
      .map((line) => line.slice(5).replace(/^ /, ''))
      .join('');
  }

  private appendToLastMessage(text: string) {
    if (!text) return;
    this.messages.update((msgs) => {
      const copy = [...msgs];
      const last = copy[copy.length - 1];
      if (last) copy[copy.length - 1] = { ...last, content: last.content + text };
      return copy;
    });
  }

  reset() {
    this.messages.set([
      { role: 'assistant', content: "New conversation. What's in your kitchen today?" }
    ]);
  }
}
