import { HttpInterceptorFn } from '@angular/common/http';

// DEMO ONLY: anyone can change this value. A real app sends a token from the login.
const DEMO_CUSTOMER = 'ana';

export const customerInterceptor: HttpInterceptorFn = (request, next) => {
  if (!request.url.startsWith('/api/')) {
    return next(request);
  }
  return next(request.clone({ setHeaders: { 'X-Customer': DEMO_CUSTOMER } }));
};
