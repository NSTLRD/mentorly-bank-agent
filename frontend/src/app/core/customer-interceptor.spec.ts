import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { customerInterceptor } from './customer-interceptor';

describe('customerInterceptor', () => {
  let http: HttpClient;
  let backend: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([customerInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpClient);
    backend = TestBed.inject(HttpTestingController);
  });

  it('adds the customer to every call to our API', () => {
    http.get('/api/account').subscribe();
    expect(backend.expectOne('/api/account').request.headers.get('X-Customer')).toBe('ana');
  });

  it('never sends the customer to another server', () => {
    http.get('https://example.com/rates').subscribe();
    const { request } = backend.expectOne('https://example.com/rates');
    expect(request.headers.has('X-Customer')).toBe(false);
  });
});
