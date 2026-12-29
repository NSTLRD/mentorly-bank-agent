import { CurrencyPipe } from '@angular/common';
import { Component, computed, input, output } from '@angular/core';

import { PendingCall } from './agent-reply';
import { toTransfer } from './transfer';

@Component({
  selector: 'app-approval-card',
  imports: [CurrencyPipe],
  templateUrl: './approval-card.html',
  styleUrl: './approval-card.css',
})
export class ApprovalCard {
  readonly calls = input.required<readonly PendingCall[]>();
  readonly decided = output<boolean>();

  protected readonly requests = computed(() =>
    this.calls().map((call) => ({ call, transfer: toTransfer(call) })),
  );
}
