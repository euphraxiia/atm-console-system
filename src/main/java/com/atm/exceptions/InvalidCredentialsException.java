package com.atm.exceptions;

// Thrown when login details are wrong
public class InvalidCredentialsException extends Exception {

    public InvalidCredentialsException(String message) {
        super(message);
    }
}

