import { CurrencyPipe } from '@angular/common';
import { Component, inject } from '@angular/core';

import { AccountStore } from './account-store';

@Component({
  selector: 'app-account-panel',
  imports: [CurrencyPipe],
  templateUrl: './account-panel.html',
  styleUrl: './account-panel.css',
})
export class AccountPanel {
  private readonly store = inject(AccountStore);

  protected readonly account = this.store.account;

  protected reload(): void {
    this.store.reload();
  }
}
