package com.atm.utils;

import java.math.BigDecimal;

// Simple input checks
public final class InputValidator {

    private InputValidator() {
    }

    public static boolean isNonEmpty(String value) {
        return value != null && !value.isBlank();
    }

    public static boolean isPositiveAmount(BigDecimal amount) {
        return amount != null && amount.compareTo(BigDecimal.ZERO) > 0;
    }

    public static boolean isMenuChoice(int choice, int min, int max) {
        return choice >= min && choice <= max;
    }

    public static BigDecimal parseAmount(String input) throws NumberFormatException {
        String trimmed = input == null ? "" : input.trim();
        if (trimmed.isEmpty()) {
            throw new NumberFormatException("Empty amount");
        }
        // simple validation loop
        for (char c : trimmed.toCharArray()) {
            if (!Character.isDigit(c) && c != '.') {
                throw new NumberFormatException("Invalid characters in amount");
            }
        }
        return new BigDecimal(trimmed);
    }
}

