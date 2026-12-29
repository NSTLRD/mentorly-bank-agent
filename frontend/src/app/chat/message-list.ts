import { Component, input } from '@angular/core';

import { ChatMessage } from './chat-message';

@Component({
  selector: 'app-message-list',
  template: `
    @for (message of messages(); track $index) {
      <p [class]="message.author">{{ message.text }}</p>
    }
  `,
  styleUrl: './message-list.css',
})
export class MessageList {
  readonly messages = input.required<readonly ChatMessage[]>();
}
