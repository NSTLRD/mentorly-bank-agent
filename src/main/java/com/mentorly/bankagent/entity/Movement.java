package com.mentorly.bankagent.entity;

import java.math.BigDecimal;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.jspecify.annotations.Nullable;

@Entity
public class Movement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private @Nullable Long id;

    private String customerId;
    private String description;
    private BigDecimal amount;

    protected Movement() {
    }

    public Movement(String customerId, String description, BigDecimal amount) {
        this.customerId = customerId;
        this.description = description;
        this.amount = amount;
    }

    public @Nullable Long getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
