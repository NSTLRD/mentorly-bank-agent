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

  it.each([
    { status: 401, words: 'sign in again' },
    { status: 403, words: 'do not have permission' },
  ])('explains a $status that comes without a body', ({ status, words }) => {
    expect(describeError(new HttpErrorResponse({ status }))).toContain(words);
  });
});
