import { Component, ElementRef, afterRenderEffect, inject, viewChild } from '@angular/core';

import { ApprovalCard } from './approval-card';
import { ChatStore } from './chat-store';
import { MessageForm } from './message-form';
import { MessageList } from './message-list';

@Component({
  selector: 'app-chat-panel',
  imports: [ApprovalCard, MessageForm, MessageList],
  templateUrl: './chat-panel.html',
  styleUrl: './chat-panel.css',
})
export class ChatPanel {
  protected readonly store = inject(ChatStore);
  protected readonly suggestions = ['What is my balance?', 'How much did I spend on coffee?'];

  private readonly log = viewChild.required<ElementRef<HTMLElement>>('log');
  private readonly messageForm = viewChild.required(MessageForm);

  constructor() {
    afterRenderEffect(() => this.scrollToTheEnd());
  }

  protected send(text: string): void {
    void this.store.send(text);
    this.messageForm().focus();
  }

  protected decide(approved: boolean): void {
    void this.store.decide(approved);
    this.messageForm().focus();
  }

  private scrollToTheEnd(): void {
    this.store.messages();
    this.store.pendingCalls();
    this.store.waiting();
    const log = this.log().nativeElement;
    log.scrollTop = log.scrollHeight;
  }
}
