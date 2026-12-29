package com.mentorly.bankagent.exception;

public class AccountNotFoundException extends BankException {

    public AccountNotFoundException(String customerId) {
        super("Account not found: " + customerId);
    }
}
