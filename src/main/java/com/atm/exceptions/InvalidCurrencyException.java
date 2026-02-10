package com.atm.exceptions;

// Thrown when a currency is not supported
public class InvalidCurrencyException extends Exception {

    public InvalidCurrencyException(String message) {
        super(message);
    }
}

