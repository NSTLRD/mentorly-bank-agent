export interface ChatMessage {
  readonly author: 'customer' | 'assistant';
  readonly text: string;
}
