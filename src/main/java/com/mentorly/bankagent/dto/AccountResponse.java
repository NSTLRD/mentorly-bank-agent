package com.mentorly.bankagent.dto;

import java.math.BigDecimal;
import java.util.List;

public record AccountResponse(String customerId, BigDecimal balance, List<MovementResponse> movements) {
}
