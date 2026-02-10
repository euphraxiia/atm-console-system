package com.atm.dao;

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

import com.atm.models.Currency;
import com.atm.models.Transaction;
import com.atm.models.TransactionType;

// DAO for transactions table
public class TransactionDAO {

    private static final Logger LOGGER = Logger.getLogger(TransactionDAO.class.getName());

    private final Connection connection;

    public TransactionDAO(Connection connection) {
        this.connection = connection;
    }

    public List<Transaction> findByAccountId(long accountId) throws SQLException {
        String sql = "SELECT transaction_id, account_id, transaction_type, amount, currency, timestamp, description " +
                     "FROM transactions WHERE account_id = ?";
        List<Transaction> list = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, accountId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error loading transactions", e);
            throw e;
        }
        return list;
    }

    public void insert(Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions (account_id, transaction_type, amount, currency, timestamp, description) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, transaction.getAccountId());
            ps.setString(2, transaction.getType().name());
            ps.setBigDecimal(3, transaction.getAmount());
            ps.setString(4, transaction.getCurrency().name());
            long ts = transaction.getTimestamp().toEpochSecond(ZoneOffset.UTC);
            ps.setLong(5, ts);
            ps.setString(6, transaction.getDescription());
            ps.executeUpdate();
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error inserting transaction", e);
            throw e;
        }
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        Transaction t = new Transaction();
        t.setId(rs.getLong("transaction_id"));
        t.setAccountId(rs.getLong("account_id"));
        t.setType(TransactionType.valueOf(rs.getString("transaction_type")));
        t.setAmount(rs.getBigDecimal("amount"));
        t.setCurrency(Currency.valueOf(rs.getString("currency")));
        long epoch = rs.getLong("timestamp");
        t.setTimestamp(LocalDateTime.ofEpochSecond(epoch, 0, ZoneOffset.UTC));
        t.setDescription(rs.getString("description"));
        return t;
    }
}

