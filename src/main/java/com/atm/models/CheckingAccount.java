package com.atm.models;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// Simple cheque account
public class CheckingAccount extends Account {

    public CheckingAccount() {
        super();
    }

    public CheckingAccount(long id, long userId, BigDecimal balance, Currency currency, LocalDateTime createdAt) {
        super(id, userId, balance, currency, createdAt);
    }

    @Override
    public String getAccountType() {
        return "CHECKING";
    }
}

