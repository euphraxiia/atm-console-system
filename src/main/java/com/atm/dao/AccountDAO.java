package com.atm.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.atm.models.Account;
import com.atm.models.CheckingAccount;
import com.atm.models.Currency;
import com.atm.models.SavingsAccount;

// DAO for accounts table
public class AccountDAO {

    private static final Logger LOGGER = Logger.getLogger(AccountDAO.class.getName());

    private final Connection connection;

    public AccountDAO(Connection connection) {
        this.connection = connection;
    }

    public Account findById(long accountId) throws SQLException {
        String sql = "SELECT account_id, user_id, account_type, balance, currency, created_at " +
                     "FROM accounts WHERE account_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding account by id", e);
            throw e;
        }
        return null;
    }

    public List<Account> findByUserId(long userId) throws SQLException {
        String sql = "SELECT account_id, user_id, account_type, balance, currency, created_at " +
                     "FROM accounts WHERE user_id = ?";
        List<Account> accounts = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error finding accounts by user id", e);
            throw e;
        }
        return accounts;
    }

    public void updateBalance(long accountId, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setBigDecimal(1, newBalance);
            ps.setLong(2, accountId);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating balance", e);
            throw e;
        }
    }

    public void updateCurrency(long accountId, Currency currency) throws SQLException {
        String sql = "UPDATE accounts SET currency = ? WHERE account_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, currency.name());
            ps.setLong(2, accountId);
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error updating currency", e);
            throw e;
        }
    }

    public Account create(Account account) throws SQLException {
        String sql = "INSERT INTO accounts (user_id, account_type, balance, currency, created_at) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, account.getUserId());
            ps.setString(2, account.getAccountType());
            ps.setBigDecimal(3, account.getBalance());
            ps.setString(4, account.getCurrency().name());
            long now = LocalDateTime.now().toEpochSecond(ZoneOffset.UTC);
            ps.setLong(5, now);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    account.setId(rs.getLong(1));
                    account.setCreatedAt(LocalDateTime.ofEpochSecond(now, 0, ZoneOffset.UTC));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error creating account", e);
            throw e;
        }
        return account;
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        long id = rs.getLong("account_id");
        long userId = rs.getLong("user_id");
        String type = rs.getString("account_type");
        BigDecimal balance = rs.getBigDecimal("balance");
        Currency currency = Currency.valueOf(rs.getString("currency"));
        long createdEpoch = rs.getLong("created_at");
        LocalDateTime createdAt = LocalDateTime.ofEpochSecond(createdEpoch, 0, ZoneOffset.UTC);

        Account account;
        if ("SAVINGS".equalsIgnoreCase(type)) {
            account = new SavingsAccount(id, userId, balance, currency, createdAt);
        } else {
            account = new CheckingAccount(id, userId, balance, currency, createdAt);
        }
        return account;
    }
}

