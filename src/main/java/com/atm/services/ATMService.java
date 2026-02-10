package com.atm.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.atm.dao.AccountDAO;
import com.atm.dao.TransactionDAO;
import com.atm.exceptions.InsufficientFundsException;
import com.atm.models.Account;
import com.atm.models.Currency;
import com.atm.models.Transaction;
import com.atm.models.TransactionType;
import com.atm.utils.InputValidator;

// Core ATM business logic
public class ATMService implements Transactable {

    private static final Logger LOGGER = Logger.getLogger(ATMService.class.getName());

    private final Connection connection;
    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;
    private final CurrencyService currencyService;

    // cache accounts in memory
    private final Map<Long, Account> accountCache = new HashMap<>();

    public ATMService(Connection connection,
                      AccountDAO accountDAO,
                      TransactionDAO transactionDAO,
                      CurrencyService currencyService) {
        this.connection = connection;
        this.accountDAO = accountDAO;
        this.transactionDAO = transactionDAO;
        this.currencyService = currencyService;
    }

    @Override
    public Account loadAccount(long accountId) throws SQLException {
        if (accountCache.containsKey(accountId)) {
            return accountCache.get(accountId);
        }
        Account account = accountDAO.findById(accountId);
        if (account != null) {
            accountCache.put(accountId, account);
        }
        return account;
    }

    @Override
    public List<Account> loadUserAccounts(long userId) throws SQLException {
        List<Account> accounts = accountDAO.findByUserId(userId);
        for (Account account : accounts) {
            accountCache.put(account.getId(), account);
        }
        return accounts;
    }

    @Override
    public void deposit(long accountId, BigDecimal amount, Currency inputCurrency) throws SQLException {
        if (!InputValidator.isPositiveAmount(amount)) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        Account account = loadAccount(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Account not found");
        }
        BigDecimal converted = currencyService.convert(amount, inputCurrency, account.getCurrency());
        BigDecimal newBalance = account.getBalance().add(converted);
        applyTransaction(account, converted, newBalance, TransactionType.DEPOSIT, "Cash deposit");
    }

    @Override
    public void withdraw(long accountId, BigDecimal amount, Currency inputCurrency)
            throws SQLException, InsufficientFundsException {
        if (!InputValidator.isPositiveAmount(amount)) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        Account account = loadAccount(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Account not found");
        }
        BigDecimal converted = currencyService.convert(amount, inputCurrency, account.getCurrency());
        BigDecimal newBalance = account.getBalance().subtract(converted);
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InsufficientFundsException("Not enough funds for withdrawal");
        }
        applyTransaction(account, converted.negate(), newBalance, TransactionType.WITHDRAWAL, "Cash withdrawal");
    }

    @Override
    public List<Transaction> getRecentTransactions(long accountId) throws SQLException {
        List<Transaction> list = transactionDAO.findByAccountId(accountId);
        // copy into ArrayList for sorting
        List<Transaction> copy = new ArrayList<>(list);
        sortTransactionsByDateDescending(copy);
        return copy;
    }

    public List<Transaction> findTransactionsAboveAmount(long accountId, BigDecimal minAmount) throws SQLException {
        List<Transaction> all = getRecentTransactions(accountId);
        List<Transaction> result = new ArrayList<>();
        // simple linear search
        for (Transaction t : all) {
            if (t.getAmount().abs().compareTo(minAmount) >= 0) {
                result.add(t);
            }
        }
        return result;
    }

    public void changeAccountCurrency(long accountId, Currency newCurrency) throws SQLException {
        Account account = loadAccount(accountId);
        if (account == null) {
            throw new IllegalArgumentException("Account not found");
        }
        accountDAO.updateCurrency(accountId, newCurrency);
        account.setCurrency(newCurrency);
    }

    private void applyTransaction(Account account,
                                  BigDecimal delta,
                                  BigDecimal newBalance,
                                  TransactionType type,
                                  String description) throws SQLException {
        try {
            connection.setAutoCommit(false);
            accountDAO.updateBalance(account.getId(), newBalance);
            account.setBalance(newBalance);

            Transaction transaction = new Transaction();
            transaction.setAccountId(account.getId());
            transaction.setType(type);
            transaction.setAmount(delta);
            transaction.setCurrency(account.getCurrency());
            transaction.setTimestamp(LocalDateTime.now());
            transaction.setDescription(description);

            transactionDAO.insert(transaction);

            connection.commit();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error applying transaction, rolling back", e);
            try {
                connection.rollback();
            } catch (SQLException rollbackEx) {
                LOGGER.log(Level.SEVERE, "Rollback failed", rollbackEx);
            }
            throw e;
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Failed to reset auto-commit", e);
            }
        }
    }

    private void sortTransactionsByDateDescending(List<Transaction> transactions) {
        // insertion sort to show algorithm
        for (int i = 1; i < transactions.size(); i++) {
            Transaction key = transactions.get(i);
            int j = i - 1;
            while (j >= 0 &&
                   transactions.get(j).getTimestamp().isBefore(key.getTimestamp())) {
                transactions.set(j + 1, transactions.get(j));
                j = j - 1;
            }
            transactions.set(j + 1, key);
        }
    }
}

