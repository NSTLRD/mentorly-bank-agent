import { httpResource } from '@angular/common/http';
import { Service } from '@angular/core';

import { Account } from './account';

@Service()
export class AccountStore {
  private readonly resource = httpResource<Account>(() => '/api/account');

  readonly account = this.resource.asReadonly();

  reload(): void {
    this.resource.reload();
  }
}
