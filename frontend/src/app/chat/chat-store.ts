import { Service, inject, signal } from '@angular/core';
import { Observable, firstValueFrom } from 'rxjs';

import { AccountStore } from '../account/account-store';
import { describeError } from '../core/describe-error';
import { AgentApi } from './agent-api';
import { AgentReply, PendingCall } from './agent-reply';
import { ChatMessage } from './chat-message';

@Service()
export class ChatStore {
  private readonly agentApi = inject(AgentApi);
  private readonly accountStore = inject(AccountStore);

  private readonly messagesState = signal<readonly ChatMessage[]>([]);
  private readonly pendingCallsState = signal<readonly PendingCall[]>([]);
  private readonly waitingState = signal(false);
  private readonly errorState = signal<string | null>(null);

  readonly messages = this.messagesState.asReadonly();
  readonly pendingCalls = this.pendingCallsState.asReadonly();
  readonly waiting = this.waitingState.asReadonly();
  readonly error = this.errorState.asReadonly();

  send(text: string): Promise<void> {
    this.addMessage({ author: 'customer', text });
    return this.ask(this.agentApi.chat(text));
  }

  decide(approved: boolean): Promise<void> {
    this.addMessage({ author: 'customer', text: approved ? 'Approved' : 'Rejected' });
    return this.ask(this.agentApi.decide(approved));
  }

  private async ask(request: Observable<AgentReply>): Promise<void> {
    this.pendingCallsState.set([]);
    this.errorState.set(null);
    this.waitingState.set(true);
    try {
      this.show(await firstValueFrom(request));
    } catch (error) {
      this.errorState.set(describeError(error));
    } finally {
      this.waitingState.set(false);
      this.accountStore.reload();
    }
  }

  private show(reply: AgentReply): void {
    if (reply.text) {
      this.addMessage({ author: 'assistant', text: reply.text });
    }
    this.pendingCallsState.set(reply.needsApproval);
  }

  private addMessage(message: ChatMessage): void {
    this.messagesState.update((messages) => [...messages, message]);
  }
}
