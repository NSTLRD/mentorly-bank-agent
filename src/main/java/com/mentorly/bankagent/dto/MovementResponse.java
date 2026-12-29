package com.mentorly.bankagent.dto;

import java.math.BigDecimal;

public record MovementResponse(String description, BigDecimal amount) {
}
