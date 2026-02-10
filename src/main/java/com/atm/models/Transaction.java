package com.atm.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Simple transaction record
public class Transaction {

    private long id;
    private long accountId;
    private TransactionType type;
    private BigDecimal amount;
    private Currency currency;
    private LocalDateTime timestamp;
    private String description;

    public Transaction() {
    }

    public Transaction(long id,
                       long accountId,
                       TransactionType type,
                       BigDecimal amount,
                       Currency currency,
                       LocalDateTime timestamp,
                       String description) {
        this.id = id;
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.currency = currency;
        this.timestamp = timestamp;
        this.description = description;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getAccountId() {
        return accountId;
    }

    public void setAccountId(long accountId) {
        this.accountId = accountId;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Currency getCurrency() {
        return currency;
    }

    public void setCurrency(Currency currency) {
        this.currency = currency;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

