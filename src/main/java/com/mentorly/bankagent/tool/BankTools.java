package com.mentorly.bankagent.tool;

import java.math.BigDecimal;
import java.util.List;

import com.mentorly.bankagent.dto.MovementResponse;
import com.mentorly.bankagent.service.AccountService;

import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class BankTools {

    public static final String CUSTOMER_ID = "customerId";

    private final AccountService accountService;

    public BankTools(AccountService accountService) {
        this.accountService = accountService;
    }

    @Tool(description = "Get the current account balance of the signed-in customer, in US dollars")
    public BigDecimal getBalance(ToolContext context) {
        return accountService.getBalance(customerId(context));
    }

    @Tool(description = "List the latest account movements of the signed-in customer, newest first. Negative amounts are expenses.")
    public List<MovementResponse> getMovements(ToolContext context) {
        return accountService.getMovements(customerId(context));
    }

    @Tool(description = "Transfer money from the signed-in customer to another customer. Returns the new balance.",
          requiresConfirmation = true)
    public BigDecimal transferMoney(
            @ToolParam(description = "Customer id of the recipient, in lowercase, for example: luis") String to,
            @ToolParam(description = "Amount in US dollars, greater than zero") BigDecimal amount,
            ToolContext context) {
        return accountService.transfer(customerId(context), to, amount);
    }

    private static String customerId(ToolContext context) {
        return (String) context.getContext().get(CUSTOMER_ID);
    }
}
