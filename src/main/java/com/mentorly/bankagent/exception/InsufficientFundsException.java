package com.mentorly.bankagent.exception;

public class InsufficientFundsException extends BankException {

    public InsufficientFundsException() {
        super("Insufficient funds");
    }
}
