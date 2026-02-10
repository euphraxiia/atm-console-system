package com.atm.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Simple savings account
public class SavingsAccount extends Account {

    public SavingsAccount() {
        super();
    }

    public SavingsAccount(long id, long userId, BigDecimal balance, Currency currency, LocalDateTime createdAt) {
        super(id, userId, balance, currency, createdAt);
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }
}

