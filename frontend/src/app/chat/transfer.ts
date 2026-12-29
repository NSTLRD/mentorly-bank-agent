import { PendingCall } from './agent-reply';

export interface Transfer {
  readonly to: string;
  readonly amount: number;
}

/** Reads a pending call as a transfer, or answers null when it is another tool. */
export function toTransfer(call: PendingCall): Transfer | null {
  if (call.tool !== 'transferMoney') {
    return null;
  }
  const values: unknown = JSON.parse(call.arguments);
  return isTransfer(values) ? values : null;
}

function isTransfer(values: unknown): values is Transfer {
  return (
    typeof values === 'object' &&
    values !== null &&
    'to' in values &&
    typeof values.to === 'string' &&
    'amount' in values &&
    typeof values.amount === 'number'
  );
}
