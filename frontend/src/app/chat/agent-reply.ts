export interface AgentReply {
  readonly text: string | null;
  readonly needsApproval: readonly PendingCall[];
}

/** Something the agent wants to do. The server waits for the customer's decision. */
export interface PendingCall {
  readonly tool: string;
  /** JSON, exactly as the model wrote it. */
  readonly arguments: string;
}
