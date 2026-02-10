package com.atm.utils;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

// Tests for InputValidator
class InputValidatorTest {

    @Test
    void isNonEmpty_blankString_returnsFalse() {
        assertThat(InputValidator.isNonEmpty("   ")).isFalse();
    }

    @Test
    void isPositiveAmount_positiveValue_returnsTrue() {
        assertThat(InputValidator.isPositiveAmount(new BigDecimal("10.00"))).isTrue();
    }

    @Test
    void parseAmount_invalidCharacters_throwsNumberFormatException() {
        assertThrows(NumberFormatException.class,
                () -> InputValidator.parseAmount("12a3"));
    }
}

