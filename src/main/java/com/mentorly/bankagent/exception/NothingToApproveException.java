package com.mentorly.bankagent.exception;

public class NothingToApproveException extends BankException {

    public NothingToApproveException() {
        super("Nothing to approve");
    }
}
