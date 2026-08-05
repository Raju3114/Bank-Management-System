package com.bank.util;

import com.bank.exception.DatabaseException;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.stream.Collectors;

/**
 * Utility class to programmatically initialize the MySQL database schema.
 * Connects to the database server, creates the database if missing,
 * and executes the schema DDL/DML statements.
 *
 * <p>Connection settings come from {@link DbConfig} (environment variables
 * {@code DB_HOST}/{@code DB_PORT}/{@code DB_NAME}/{@code DB_USER}/{@code DB_PASSWORD}
 * first, then local/property overrides).
 */
public class DatabaseInitializer {

    private DatabaseInitializer() {}

    /**
     * Initializes the database: creates the configured database and executes the DDL tables script.
     */
    public static void initializeDatabase() {
        String dbName = DbConfig.getDatabaseName();
        String serverUrl = DbConfig.buildJdbcUrl("");
        String dbUrl = DbConfig.getJdbcUrl();
        String user = DbConfig.getUser();
        String password = DbConfig.getPassword();

        System.out.println("[DB INIT] Checking database connection and initializing schema...");

        // Step 1: Connect to the server (without a database) to create the database if not exists
        try (Connection conn = DriverManager.getConnection(serverUrl, user, password);
             Statement stmt = conn.createStatement()) {

            String escapedName = dbName.replace("`", "``");
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + escapedName + "`;");
            System.out.println("[DB INIT] Database '" + dbName + "' verified/created.");

        } catch (Exception e) {
            System.err.println("[DB INIT ERROR] Failed to connect to MySQL database server at "
                    + DbConfig.getHost() + ":" + DbConfig.getPort() + ".");
            System.err.println("[DB INIT ERROR] Please ensure MySQL Server is installed and running, and that "
                    + "DB_HOST / DB_PORT / DB_USER / DB_PASSWORD (or db.local.properties) are correct.");
            throw new DatabaseException("Failed to connect to MySQL server to verify/create database", e);
        }

        // Step 2: Connect directly to the application database and execute the schema script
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

            // Honor a custom DB_NAME (e.g. DB_NAME=my_bank) when running the script
            schemaSql = schemaSql.replace("bank_db", dbName);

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
