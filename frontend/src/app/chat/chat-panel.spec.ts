import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AgentReply } from './agent-reply';
import { ChatPanel } from './chat-panel';

const TRANSFER: AgentReply = {
  text: null,
  needsApproval: [{ tool: 'transferMoney', arguments: '{"to":"luis","amount":100}' }],
};

describe('ChatPanel', () => {
  let fixture: ComponentFixture<ChatPanel>;
  let backend: HttpTestingController;
  let page: HTMLElement;

  beforeEach(async () => {
    TestBed.configureTestingModule({ providers: [provideHttpClientTesting()] });
    backend = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ChatPanel);
    page = fixture.nativeElement;
    fixture.detectChanges();
    answerAccount();
    await fixture.whenStable();
  });

  it('sends the message and shows the answer', async () => {
    write('What is my balance?');
    expect(page.textContent).toContain('Thinking…');

    await answer('/api/chat', { text: 'Your balance is $1,250.00.', needsApproval: [] });

    expect(page.textContent).not.toContain('Thinking…');
    expect(page.querySelector('.assistant')?.textContent).toBe('Your balance is $1,250.00.');
  });

  it('does not send a blank message', () => {
    write('   ');
    backend.expectNone('/api/chat');
  });

  it.each([
    { button: 'Approve', approved: true },
    { button: 'Reject', approved: false },
  ])('$button answers the pending transfer', async ({ button, approved }) => {
    write('Send 100 dollars to Luis');
    await answer('/api/chat', TRANSFER);
    expect(page.querySelector('app-approval-card')?.textContent).toContain('$100.00');

    click(button);

    expect(page.querySelector('app-approval-card')).toBeNull();
    const decision = backend.expectOne('/api/decision');
    expect(decision.request.body).toEqual({ approved });
  });

  it('loads the account again after a decision', async () => {
    write('Send 100 dollars to Luis');
    await answer('/api/chat', TRANSFER);
    click('Approve');
    backend.expectOne('/api/decision').flush({ text: 'Done', needsApproval: [] });
    await settle();
    backend.expectOne('/api/account');
  });

  it('shows the error of the backend and lets the customer write again', async () => {
    write('Hello');
    backend
      .expectOne('/api/chat')
      .flush({ detail: 'Nothing to approve' }, { status: 409, statusText: 'Conflict' });
    await settle();
    answerAccount();
    await fixture.whenStable();

    expect(page.querySelector('[role=alert]')?.textContent).toBe('Nothing to approve');
    write('Hello again');
    backend.expectOne('/api/chat');
  });

  function write(text: string): void {
    const input = page.querySelector('input')!;
    input.value = text;
    input.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    page.querySelector('form')!.dispatchEvent(new Event('submit', { cancelable: true }));
    fixture.detectChanges();
  }

  function click(label: string): void {
    const buttons = Array.from(page.querySelectorAll('button'));
    buttons.find((button) => button.textContent?.trim() === label)?.click();
    fixture.detectChanges();
  }

  async function answer(url: string, reply: AgentReply): Promise<void> {
    backend.expectOne(url).flush(reply);
    await settle();
    answerAccount();
    await fixture.whenStable();
  }

  /** Lets the pending promises finish, and draws the result. */
  async function settle(): Promise<void> {
    await new Promise((resolve) => setTimeout(resolve));
    fixture.detectChanges();
  }

  function answerAccount(): void {
    backend.expectOne('/api/account').flush({ customerId: 'ana', balance: 1250, movements: [] });
  }
});
