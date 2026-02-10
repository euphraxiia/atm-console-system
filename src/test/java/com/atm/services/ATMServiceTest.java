package com.atm.services;

import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.atm.dao.AccountDAO;
import com.atm.dao.TransactionDAO;
import com.atm.exceptions.InsufficientFundsException;
import com.atm.models.Account;
import com.atm.models.CheckingAccount;
import com.atm.models.Currency;
import com.atm.models.Transaction;

// Tests for ATMService
class ATMServiceTest {

    private Connection connection;
    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;
    private CurrencyService currencyService;
    private ATMService atmService;

    @BeforeEach
    void setUp() {
        connection = mock(Connection.class);
        accountDAO = mock(AccountDAO.class);
        transactionDAO = mock(TransactionDAO.class);
        currencyService = new CurrencyService();
        atmService = new ATMService(connection, accountDAO, transactionDAO, currencyService);
    }

    @Test
    void deposit_validAmount_updatesBalanceAndInsertsTransaction() throws Exception {
        Account account = new CheckingAccount(1L, 1L, new BigDecimal("100.00"), Currency.ZAR, LocalDateTime.now());
        when(accountDAO.findById(1L)).thenReturn(account);

        atmService.deposit(1L, new BigDecimal("50.00"), Currency.ZAR);

        verify(accountDAO).updateBalance(1L, new BigDecimal("150.00"));
        verify(transactionDAO).insert(any(Transaction.class));
    }

    @Test
    void withdraw_insufficientFunds_throwsInsufficientFundsException() throws Exception {
        Account account = new CheckingAccount(1L, 1L, new BigDecimal("100.00"), Currency.ZAR, LocalDateTime.now());
        when(accountDAO.findById(1L)).thenReturn(account);

        assertThrows(InsufficientFundsException.class,
                () -> atmService.withdraw(1L, new BigDecimal("200.00"), Currency.ZAR));
    }

    @Test
    void findTransactionsAboveAmount_filtersByThreshold() throws Exception {
        Transaction small = new Transaction(1L, 1L, null,
                new BigDecimal("50.00"), Currency.ZAR, LocalDateTime.now().minusDays(1), "small");
        Transaction big = new Transaction(2L, 1L, null,
                new BigDecimal("500.00"), Currency.ZAR, LocalDateTime.now(), "big");
        when(transactionDAO.findByAccountId(1L)).thenReturn(List.of(small, big));

        List<Transaction> result = atmService.findTransactionsAboveAmount(1L, new BigDecimal("100.00"));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDescription()).isEqualTo("big");
    }
}

