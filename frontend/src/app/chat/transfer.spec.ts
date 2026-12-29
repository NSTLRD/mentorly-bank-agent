import { toTransfer } from './transfer';

describe('toTransfer', () => {
  it('reads a pending transfer', () => {
    const call = { tool: 'transferMoney', arguments: '{"to":"luis","amount":100}' };
    expect(toTransfer(call)).toEqual({ to: 'luis', amount: 100 });
  });

  it.each([
    { tool: 'closeAccount', arguments: '{}' },
    { tool: 'transferMoney', arguments: '{"to":"luis"}' },
  ])('answers null for $tool $arguments', (call) => {
    expect(toTransfer(call)).toBeNull();
  });
});
