import { Component, inject } from '@angular/core';

import { AccountPanel } from './account/account-panel';
import { ChatPanel } from './chat/chat-panel';
import { Auth } from './core/auth';

@Component({
  selector: 'app-root',
  imports: [AccountPanel, ChatPanel],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {
  private readonly auth = inject(Auth);

  protected signOut(): void {
    void this.auth.signOut();
  }
}
