package com.bank.util;

import com.bank.exception.DatabaseException;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utility class to manage database connections using JDBC.
 * It loads the connection details from 'db.properties' in the classpath.
 * Explains standard JDBC Connection lifecycle in interviews.
 */
public class DatabaseConnection {

    private static String url;
    private static String user;
    private static String password;

    // Static initializer to load database properties once when the class is loaded
    static {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                properties.load(input);
                url = properties.getProperty("db.url");
                user = properties.getProperty("db.user");
                password = properties.getProperty("db.password");
            } else {
                // Fallback to defaults if properties file is missing
                System.err.println("[WARN] db.properties not found, falling back to default configuration.");
                url = "jdbc:mysql://localhost:3306/bank_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
                user = "root";
                password = "root";
            }
            
            // Explicitly load the MySQL JDBC Driver class to verify driver availability
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            throw new DatabaseException("Failed to initialize JDBC Driver or load db.properties", e);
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
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DatabaseException("Failed to connect to the MySQL database. Please verify if the database is running and credentials are correct.", e);
        }
    }
}
