package com.atm.utils;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

import com.atm.models.Currency;

// Formats money values
public final class CurrencyFormatter {

    private static final Map<Currency, Locale> LOCALES = new EnumMap<>(Currency.class);

    static {
        LOCALES.put(Currency.ZAR, new Locale("en", "ZA"));
        LOCALES.put(Currency.USD, Locale.US);
        LOCALES.put(Currency.EUR, Locale.GERMANY);
        LOCALES.put(Currency.GBP, Locale.UK);
        LOCALES.put(Currency.JPY, Locale.JAPAN);
    }

    private CurrencyFormatter() {
    }

    public static String format(Currency currency, BigDecimal amount) {
        if (currency == null || amount == null) {
            return "";
        }
        Locale locale = LOCALES.getOrDefault(currency, new Locale("en", "ZA"));
        NumberFormat formatter = NumberFormat.getCurrencyInstance(locale);
        String formatted = formatter.format(amount);
        if (currency == Currency.ZAR && !formatted.startsWith("R")) {
            // normalise ZAR symbol
            formatted = "R " + amount.setScale(2, BigDecimal.ROUND_HALF_UP);
        }
        return formatted;
    }
}

