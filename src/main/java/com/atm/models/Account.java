package com.atm.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Base account class
public abstract class Account {

    private long id;
    private long userId;
    private BigDecimal balance;
    private Currency currency;
    private LocalDateTime createdAt;

    protected Account() {
    }

    protected Account(long id, long userId, BigDecimal balance, Currency currency, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.balance = balance;
        this.currency = currency;
        this.createdAt = createdAt;
    }

    public abstract String getAccountType();

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Currency getCurrency() {
        return currency;
    }

    public void setCurrency(Currency currency) {
        this.currency = currency;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

