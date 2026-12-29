package com.mentorly.bankagent.exception;

/** A business rule said no. The message is safe to show to the customer and to the model. */
public abstract class BankException extends RuntimeException {

    protected BankException(String message) {
        super(message);
    }
}
