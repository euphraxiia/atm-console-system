package com.atm.services;

import com.atm.exceptions.InvalidCredentialsException;
import com.atm.models.User;

// Simple auth contract
public interface Authenticatable {

    User login(String username, String password) throws InvalidCredentialsException;

    void logout(String username);
}

