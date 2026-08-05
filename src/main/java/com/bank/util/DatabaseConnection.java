package com.bank.util;

import com.bank.exception.DatabaseException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class to manage database connections using JDBC.
 * Connection details are resolved by {@link DbConfig}, which reads environment
 * variables ({@code DB_HOST}, {@code DB_PORT}, {@code DB_NAME}, {@code DB_USER},
 * {@code DB_PASSWORD}), an optional git-ignored {@code db.local.properties} override,
 * or the committed {@code db.properties} placeholder defaults.
 *
 * <p>Explains standard JDBC Connection lifecycle in interviews.
 */
public class DatabaseConnection {

    private static final String JDBC_URL = DbConfig.getJdbcUrl();
    private static final String USER = DbConfig.getUser();
    private static final String PASSWORD = DbConfig.getPassword();

    // Static initializer to load the MySQL JDBC Driver once when the class is loaded
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new DatabaseException("MySQL JDBC Driver not found on classpath", e);
        }
    }

    // Private constructor to prevent instantiation (Utility Pattern)
    private DatabaseConnection() {}

    /**
     * Establishes and returns a new connection to the MySQL database.
     * The caller is responsible for closing this connection (ideally using try-with-resources).
     *
     * @return a Connection object
     * @throws DatabaseException if connection cannot be established
     */
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new DatabaseException(
                    "Failed to connect to MySQL at " + hostPort() + ". Verify that MySQL is running and "
                    + "DB_HOST / DB_PORT / DB_NAME / DB_USER / DB_PASSWORD are correct.", e);
        }
    }

    private static String hostPort() {
        return DbConfig.getHost() + ":" + DbConfig.getPort();
    }
}
