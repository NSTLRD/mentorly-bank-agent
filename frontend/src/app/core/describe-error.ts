import { HttpErrorResponse } from '@angular/common/http';

const NO_ANSWER = 'The bank did not answer. Check your balance before you try again.';

/** Spring Security answers these two without a body. */
const SECURITY_ERRORS: Readonly<Record<number, string>> = {
  401: 'We do not know who you are. Please sign in again.',
  403: 'We know who you are, but you do not have permission to do this.',
};

/** The standard error body that Spring Boot sends: RFC 9457, "problem details". */
interface ProblemDetail {
  readonly detail: string;
}

export function describeError(error: unknown): string {
  if (!(error instanceof HttpErrorResponse)) {
    return NO_ANSWER;
  }
  if (isProblemDetail(error.error)) {
    return error.error.detail;
  }
  return SECURITY_ERRORS[error.status] ?? NO_ANSWER;
}

function isProblemDetail(body: unknown): body is ProblemDetail {
  return (
    typeof body === 'object' && body !== null && 'detail' in body && typeof body.detail === 'string'
  );
}
