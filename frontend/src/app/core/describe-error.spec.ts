import { HttpErrorResponse } from '@angular/common/http';

import { describeError } from './describe-error';

describe('describeError', () => {
  it('shows the reason that the backend gives', () => {
    const error = new HttpErrorResponse({ status: 409, error: { detail: 'Nothing to approve' } });
    expect(describeError(error)).toBe('Nothing to approve');
  });

  it.each([null, '', { status: 500 }, { detail: 42 }])('has an answer for %o', (body) => {
    const error = new HttpErrorResponse({ status: 500, error: body });
    expect(describeError(error)).toContain('did not answer');
  });
});
