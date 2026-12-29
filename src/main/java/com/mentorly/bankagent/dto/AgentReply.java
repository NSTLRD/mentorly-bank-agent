package com.mentorly.bankagent.dto;

import java.util.List;

import org.jspecify.annotations.Nullable;

public record AgentReply(@Nullable String text, List<PendingCall> needsApproval) {
}
