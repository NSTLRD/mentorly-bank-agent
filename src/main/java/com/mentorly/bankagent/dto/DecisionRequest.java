package com.mentorly.bankagent.dto;

import jakarta.validation.constraints.NotNull;

public record DecisionRequest(@NotNull Boolean approved) {
}
