package com.atm.services;

import java.sql.SQLException;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;

import com.atm.dao.UserDAO;
import com.atm.exceptions.InvalidCredentialsException;
import com.atm.models.User;
import com.atm.utils.PasswordHasher;

// Tests for AuthenticationService
class AuthenticationServiceTest {

    private UserDAO userDAO;
    private AuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        userDAO = Mockito.mock(UserDAO.class);
        authenticationService = new AuthenticationService(userDAO);
    }

    @Test
    void login_validCredentials_returnsUser() throws Exception {
        User user = new User(1L, "alice", PasswordHasher.hash("1234"), "Alice", LocalDateTime.now());
        when(userDAO.findByUsername("alice")).thenReturn(user);

        User result = authenticationService.login("alice", "1234");

        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("alice");
        assertThat(authenticationService.isLoggedIn("alice")).isTrue();
    }

    @Test
    void login_invalidPassword_throwsInvalidCredentialsException() throws Exception {
        User user = new User(1L, "alice", PasswordHasher.hash("1234"), "Alice", LocalDateTime.now());
        when(userDAO.findByUsername("alice")).thenReturn(user);

        assertThrows(InvalidCredentialsException.class,
                () -> authenticationService.login("alice", "wrong"));
    }

    @Test
    void login_databaseError_throwsInvalidCredentialsException() throws Exception {
        when(userDAO.findByUsername("alice")).thenThrow(new SQLException("boom"));

        assertThrows(InvalidCredentialsException.class,
                () -> authenticationService.login("alice", "1234"));
    }
}

