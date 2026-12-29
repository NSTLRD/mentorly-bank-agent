import { HttpErrorResponse } from '@angular/common/http';

const NO_ANSWER = 'The bank did not answer. Check your balance before you try again.';

/** The standard error body that Spring Boot sends: RFC 9457, "problem details". */
interface ProblemDetail {
  readonly detail: string;
}

export function describeError(error: unknown): string {
  if (error instanceof HttpErrorResponse && isProblemDetail(error.error)) {
    return error.error.detail;
  }
  return NO_ANSWER;
}

function isProblemDetail(body: unknown): body is ProblemDetail {
  return (
    typeof body === 'object' && body !== null && 'detail' in body && typeof body.detail === 'string'
  );
}
