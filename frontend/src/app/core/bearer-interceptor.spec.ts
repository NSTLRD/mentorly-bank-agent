import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { Auth } from './auth';
import { bearerInterceptor } from './bearer-interceptor';

describe('bearerInterceptor', () => {
  let http: HttpClient;
  let backend: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        { provide: Auth, useValue: { token: () => Promise.resolve('signed-token') } },
        provideHttpClient(withInterceptors([bearerInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
  });

  it('adds the token to every call to our API, and no customer header', async () => {
    http.get('/api/account').subscribe();
    await Promise.resolve();
    const { request } = backend.expectOne('/api/account');
    expect(request.headers.get('Authorization')).toBe('Bearer signed-token');
    expect(request.headers.has('X-Customer')).toBe(false);
  });

  it('never sends the token to another server', () => {
    http.get('https://example.com/rates').subscribe();
    const { request } = backend.expectOne('https://example.com/rates');
    expect(request.headers.has('Authorization')).toBe(false);
  });
});
