package com.mentorly.bankagent.entity;

import java.math.BigDecimal;

import com.mentorly.bankagent.exception.InsufficientFundsException;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Version;

@Entity
public class Account {

    @Id
    private String customerId;

    private BigDecimal balance;

    // Two transfers at the same time cannot both use the same balance
    @Version
    private long version;

    protected Account() {
    }

    public void withdraw(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException();
        }
        balance = balance.subtract(amount);
    }

    public void deposit(BigDecimal amount) {
        balance = balance.add(amount);
    }

    public String getCustomerId() {
        return customerId;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
