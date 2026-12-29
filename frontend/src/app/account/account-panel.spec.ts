import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AccountPanel } from './account-panel';

describe('AccountPanel', () => {
  let fixture: ComponentFixture<AccountPanel>;
  let backend: HttpTestingController;
  let page: HTMLElement;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClientTesting()] });
    backend = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(AccountPanel);
    page = fixture.nativeElement;
    fixture.detectChanges();
  });

  it('shows a loading message, then the balance and the movements', async () => {
    expect(page.textContent).toContain('Loading your account');

    backend.expectOne('/api/account').flush({
      customerId: 'ana',
      balance: 1250,
      movements: [{ description: 'Coffee shop', amount: -12.5 }],
    });
    await fixture.whenStable();

    expect(page.textContent).toContain('$1,250.00');
    expect(page.textContent).toContain('Coffee shop');
    expect(page.textContent).toContain('-$12.50');
  });

  it('lets the customer try again after an error', async () => {
    backend.expectOne('/api/account').flush(null, { status: 500, statusText: 'Server error' });
    await fixture.whenStable();
    expect(page.querySelector('[role=alert]')?.textContent).toContain('could not load');

    page.querySelector('button')?.click();
    await Promise.resolve();
    fixture.detectChanges();
    backend.expectOne('/api/account').flush({ customerId: 'ana', balance: 5, movements: [] });
    await fixture.whenStable();

    expect(page.textContent).toContain('$5.00');
  });
});
