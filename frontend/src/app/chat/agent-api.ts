import { HttpClient } from '@angular/common/http';
import { Service, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { AgentReply } from './agent-reply';

@Service()
export class AgentApi {
  private readonly http = inject(HttpClient);

  chat(message: string): Observable<AgentReply> {
    return this.http.post<AgentReply>('/api/chat', { message });
  }

  decide(approved: boolean): Observable<AgentReply> {
    return this.http.post<AgentReply>('/api/decision', { approved });
  }
}
