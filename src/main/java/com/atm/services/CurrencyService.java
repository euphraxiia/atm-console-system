package com.atm.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.EnumMap;
import java.util.Map;

import com.atm.exceptions.InvalidCurrencyException;
import com.atm.models.Currency;

// Basic currency conversion
public class CurrencyService {

    // Rate shows how many ZAR for one unit of the currency
    private final Map<Currency, BigDecimal> toZarRates = new EnumMap<>(Currency.class);

    public CurrencyService() {
        // simple fixed demo rates
        toZarRates.put(Currency.ZAR, BigDecimal.ONE);
        toZarRates.put(Currency.USD, new BigDecimal("18.00"));
        toZarRates.put(Currency.EUR, new BigDecimal("20.00"));
        toZarRates.put(Currency.GBP, new BigDecimal("23.00"));
        toZarRates.put(Currency.JPY, new BigDecimal("0.13"));
    }

    public BigDecimal convert(BigDecimal amount, Currency from, Currency to) {
        if (amount == null || from == null || to == null) {
            return BigDecimal.ZERO;
        }
        if (from == to) {
            return amount;
        }
        BigDecimal fromRate = toZarRates.get(from);
        BigDecimal toRate = toZarRates.get(to);
        if (fromRate == null || toRate == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal inZar = amount.multiply(fromRate);
        return inZar.divide(toRate, 2, RoundingMode.HALF_UP);
    }

    public Currency parseCurrencyCode(String code) throws InvalidCurrencyException {
        if (code == null || code.isBlank()) {
            throw new InvalidCurrencyException("Currency code is empty");
        }
        try {
            return Currency.valueOf(code.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new InvalidCurrencyException("Unknown currency code: " + code);
        }
    }
}

