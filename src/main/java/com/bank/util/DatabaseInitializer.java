package com.bank.util;

import com.bank.exception.DatabaseException;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Utility class to programmatically initialize the MySQL database schema.
 * Connects to the database server, creates the database if missing, 
 * and executes the schema DDL/DML statements.
 */
public class DatabaseInitializer {

    private static String serverUrl;
    private static String dbUrl;
    private static String user;
    private static String password;

    static {
        Properties properties = new Properties();
        try (InputStream input = DatabaseInitializer.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                properties.load(input);
                dbUrl = properties.getProperty("db.url");
                user = properties.getProperty("db.user");
                password = properties.getProperty("db.password");
            } else {
                dbUrl = "jdbc:mysql://localhost:3306/bank_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
                user = "root";
                password = "root";
            }
            
            // Extract the server URL (without the database name) to allow database creation
            // e.g., jdbc:mysql://localhost:3306/bank_db?... -> jdbc:mysql://localhost:3306/?...
            serverUrl = dbUrl.replace("/bank_db", "/");
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (Exception e) {
            throw new DatabaseException("Failed to load database properties for initialization", e);
        }
    }

    private DatabaseInitializer() {}

    /**
     * Initializes the database: creates bank_db database and executes DDL tables script.
     */
    public static void initializeDatabase() {
        System.out.println("[DB INIT] Checking database connection and initializing schema...");
        
        // Step 1: Connect to server without database to create the database if not exists
        try (Connection conn = DriverManager.getConnection(serverUrl, user, password);
             Statement stmt = conn.createStatement()) {
            
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS bank_db;");
            System.out.println("[DB INIT] Database 'bank_db' verified/created.");
            
        } catch (Exception e) {
            System.err.println("[DB INIT ERROR] Failed to connect to MySQL database server at localhost:3306.");
            System.err.println("[DB INIT ERROR] Please ensure MySQL Server is installed, running, and credentials (root/root) are correct.");
            throw new DatabaseException("Failed to connect to MySQL server to verify/create database", e);
        }

        // Step 2: Connect directly to bank_db and execute schema script
        try (Connection conn = DriverManager.getConnection(dbUrl, user, password);
             Statement stmt = conn.createStatement();
             InputStream input = DatabaseInitializer.class.getClassLoader().getResourceAsStream("db_schema.sql")) {
            
            if (input == null) {
                throw new DatabaseException("Could not find db_schema.sql in resource path.");
            }

            // Read schema file filtering out comments and blank lines
            String schemaSql = new BufferedReader(new InputStreamReader(input))
                    .lines()
                    .map(String::trim)
                    .filter(line -> !line.isEmpty() && !line.startsWith("--") && !line.startsWith("/*"))
                    .collect(Collectors.joining("\n"));

            // Split statements by semicolon
            String[] queries = schemaSql.split(";");
            int count = 0;
            for (String query : queries) {
                String trimmedQuery = query.trim();
                if (!trimmedQuery.isEmpty()) {
                    stmt.execute(trimmedQuery);
                    count++;
                }
            }
            System.out.println("[DB INIT] Database schema initialization successful. Executed " + count + " SQL queries.");
            
        } catch (Exception e) {
            throw new DatabaseException("Failed to run db_schema.sql initialization script: " + e.getMessage(), e);
        }
    }
}
