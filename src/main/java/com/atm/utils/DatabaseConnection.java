package com.atm.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

// Singleton for SQLite connection
public final class DatabaseConnection {

    private static final Logger LOGGER = Logger.getLogger(DatabaseConnection.class.getName());
    private static final String JDBC_URL = "jdbc:sqlite:database/atm.db";

    private static DatabaseConnection instance;
    private Connection connection;

    private DatabaseConnection() {
        // hidden
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    public synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                connection = DriverManager.getConnection(JDBC_URL);
            } catch (SQLException e) {
                LOGGER.log(Level.SEVERE, "Failed to open database connection", e);
                throw e;
            }
        }
        return connection;
    }
}

