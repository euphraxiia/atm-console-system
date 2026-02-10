package com.atm.exceptions;

// Thrown when withdrawal would push balance below zero
public class InsufficientFundsException extends Exception {

    public InsufficientFundsException(String message) {
        super(message);
    }
}

