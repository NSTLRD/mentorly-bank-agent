import { Component } from '@angular/core';

import { AccountPanel } from './account/account-panel';
import { ChatPanel } from './chat/chat-panel';

@Component({
  selector: 'app-root',
  imports: [AccountPanel, ChatPanel],
  templateUrl: './app.html',
  styleUrl: './app.css',
})
export class App {}
