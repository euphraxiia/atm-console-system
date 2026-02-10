package com.atm.services;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.atm.exceptions.InvalidCurrencyException;
import com.atm.models.Currency;

// Tests for CurrencyService
class CurrencyServiceTest {

    private CurrencyService currencyService;

    @BeforeEach
    void setUp() {
        currencyService = new CurrencyService();
    }

    @Test
    void convert_sameCurrency_returnsSameAmount() {
        BigDecimal amount = new BigDecimal("100.00");
        BigDecimal result = currencyService.convert(amount, Currency.ZAR, Currency.ZAR);
        assertThat(result).isEqualByComparingTo(amount);
    }

    @Test
    void convert_nullAmount_returnsZero() {
        BigDecimal result = currencyService.convert(null, Currency.ZAR, Currency.USD);
        assertThat(result).isZero();
    }

    @Test
    void parseCurrencyCode_validCode_returnsEnum() throws Exception {
        Currency result = currencyService.parseCurrencyCode("zar");
        assertThat(result).isEqualTo(Currency.ZAR);
    }

    @Test
    void parseCurrencyCode_invalidCode_throwsInvalidCurrencyException() {
        assertThrows(InvalidCurrencyException.class,
                () -> currencyService.parseCurrencyCode("ABC"));
    }
}

