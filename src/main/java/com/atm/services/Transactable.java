package com.atm.services;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import com.atm.exceptions.InsufficientFundsException;
import com.atm.models.Account;
import com.atm.models.Currency;
import com.atm.models.Transaction;

// Simple ATM operations
public interface Transactable {

    Account loadAccount(long accountId) throws SQLException;

    List<Account> loadUserAccounts(long userId) throws SQLException;

    void deposit(long accountId, BigDecimal amount, Currency inputCurrency) throws SQLException;

    void withdraw(long accountId, BigDecimal amount, Currency inputCurrency)
            throws SQLException, InsufficientFundsException;

    List<Transaction> getRecentTransactions(long accountId) throws SQLException;
}

