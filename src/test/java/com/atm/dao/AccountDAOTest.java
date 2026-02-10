package com.atm.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.atm.models.Account;
import com.atm.models.CheckingAccount;
import com.atm.models.Currency;

// Simple integration tests for AccountDAO using in-memory SQLite
class AccountDAOTest {

    private Connection connection;
    private AccountDAO accountDAO;

    @BeforeEach
    void setUp() throws Exception {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                    CREATE TABLE accounts (
                        account_id   INTEGER PRIMARY KEY AUTOINCREMENT,
                        user_id      INTEGER NOT NULL,
                        account_type TEXT NOT NULL,
                        balance      REAL NOT NULL DEFAULT 0,
                        currency     TEXT NOT NULL DEFAULT 'ZAR',
                        created_at   INTEGER NOT NULL
                    );
                    """);
        }
        accountDAO = new AccountDAO(connection);
    }

    @AfterEach
    void tearDown() throws Exception {
        connection.close();
    }

    @Test
    void create_andFindById_roundTripsAccount() throws Exception {
        long now = LocalDateTime.now().toEpochSecond(ZoneOffset.UTC);
        Account account = new CheckingAccount(0L, 1L,
                new BigDecimal("100.00"), Currency.ZAR,
                LocalDateTime.ofEpochSecond(now, 0, ZoneOffset.UTC));

        Account created = accountDAO.create(account);
        Account loaded = accountDAO.findById(created.getId());

        assertThat(loaded).isNotNull();
        assertThat(loaded.getBalance()).isEqualByComparingTo("100.00");
    }

    @Test
    void findByUserId_returnsAccountsForUser() throws Exception {
        long now = LocalDateTime.now().toEpochSecond(ZoneOffset.UTC);
        Account a1 = new CheckingAccount(0L, 1L,
                new BigDecimal("50.00"), Currency.ZAR,
                LocalDateTime.ofEpochSecond(now, 0, ZoneOffset.UTC));
        Account a2 = new CheckingAccount(0L, 1L,
                new BigDecimal("75.00"), Currency.ZAR,
                LocalDateTime.ofEpochSecond(now, 0, ZoneOffset.UTC));
        accountDAO.create(a1);
        accountDAO.create(a2);

        List<Account> accounts = accountDAO.findByUserId(1L);

        assertThat(accounts).hasSize(2);
    }
}

