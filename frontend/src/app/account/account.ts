export interface Account {
  readonly customerId: string;
  readonly balance: number;
  readonly movements: readonly Movement[];
}

export interface Movement {
  readonly description: string;
  readonly amount: number;
}
