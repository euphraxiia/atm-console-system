package com.atm.services;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.atm.dao.UserDAO;
import com.atm.exceptions.InvalidCredentialsException;
import com.atm.models.User;
import com.atm.utils.InputValidator;
import com.atm.utils.PasswordHasher;

// Handles user login and sessions
public class AuthenticationService implements Authenticatable {

    private static final Logger LOGGER = Logger.getLogger(AuthenticationService.class.getName());

    private final UserDAO userDAO;
    private final Map<String, User> activeSessions = new HashMap<>();

    public AuthenticationService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Override
    public User login(String username, String password) throws InvalidCredentialsException {
        if (!InputValidator.isNonEmpty(username) || !InputValidator.isNonEmpty(password)) {
            throw new InvalidCredentialsException("Username or password is empty");
        }
        try {
            User user = userDAO.findByUsername(username);
            if (user == null) {
                throw new InvalidCredentialsException("User not found");
            }
            String expectedHash = user.getPasswordHash();
            String actualHash = PasswordHasher.hash(password);
            if (!expectedHash.equals(actualHash)) {
                throw new InvalidCredentialsException("Incorrect password");
            }
            activeSessions.put(username, user);
            return user;
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Login failed due to database error", e);
            throw new InvalidCredentialsException("Database error during login");
        }
    }

    @Override
    public void logout(String username) {
        activeSessions.remove(username);
    }

    public boolean isLoggedIn(String username) {
        return activeSessions.containsKey(username);
    }
}

