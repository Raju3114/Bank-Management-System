package com.bank.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/**
 * Centralized database configuration resolver.
 *
 * <p>Connection settings are resolved with the following priority (highest first):
 * <ol>
 *   <li>Environment variables: {@code DB_HOST}, {@code DB_PORT}, {@code DB_NAME},
 *       {@code DB_USER}, {@code DB_PASSWORD}</li>
 *   <li>Optional local override file: {@code ./db.local.properties} (git-ignored, for
 *       local development with real credentials)</li>
 *   <li>Classpath resource: {@code db.properties} (committed with placeholders only)</li>
 *   <li>Built-in development defaults ({@code localhost:3306/bank_db}, user {@code root})</li>
 * </ol>
 *
 * <p>Values that are blank or use the {@code ${VAR}} placeholder convention are treated
 * as "not set" so a committed placeholder can never leak a real password.
 */
public final class DbConfig {

    private static final String PLACEHOLDER_PREFIX = "${";

    private static final Properties EXTERNAL_PROPS = loadExternalOverride();
    private static final Properties CLASSPATH_PROPS = loadClasspath();

    private DbConfig() {}

    private static Properties loadClasspath() {
        Properties props = new Properties();
        try (InputStream in = DbConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException e) {
            // Non-fatal; built-in defaults will be used.
            System.err.println("[WARN] Could not load classpath db.properties: " + e.getMessage());
        }
        return props;
    }

    private static Properties loadExternalOverride() {
        Properties props = new Properties();
        Path path = Paths.get("db.local.properties");
        if (Files.exists(path)) {
            try (InputStream in = Files.newInputStream(path)) {
                props.load(in);
                System.out.println("[DB] Loaded local database override file: " + path.toAbsolutePath());
            } catch (IOException e) {
                System.err.println("[WARN] Could not read db.local.properties: " + e.getMessage());
            }
        }
        return props;
    }

    /**
     * Resolves a single configuration key across the priority chain.
     */
    private static String resolve(String envKey, String propKey, String fallback) {
        String env = System.getenv(envKey);
        if (isSet(env)) return env.trim();
        String external = EXTERNAL_PROPS.getProperty(propKey);
        if (isSet(external)) return external.trim();
        String classpath = CLASSPATH_PROPS.getProperty(propKey);
        if (isSet(classpath)) return classpath.trim();
        return fallback;
    }

    private static boolean isSet(String value) {
        return value != null && !value.trim().isEmpty() && !value.trim().startsWith(PLACEHOLDER_PREFIX);
    }

    public static String getHost() {
        return resolve("DB_HOST", "db.host", "localhost");
    }

    public static String getPort() {
        return resolve("DB_PORT", "db.port", "3306");
    }

    public static String getDatabaseName() {
        return resolve("DB_NAME", "db.name", "bank_db");
    }

    public static String getUser() {
        return resolve("DB_USER", "db.user", "root");
    }

    public static String getPassword() {
        return resolve("DB_PASSWORD", "db.password", "");
    }

    /**
     * Builds a JDBC URL for the given database name.
     * Pass an empty string to obtain a server-level URL (no database selected),
     * which is used when creating/verifying the database itself.
     */
    public static String buildJdbcUrl(String databaseName) {
        return String.format(
                "jdbc:mysql://%s:%s/%s?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true",
                getHost(), getPort(), databaseName == null ? "" : databaseName);
    }

    /** JDBC URL pointing at the configured application database. */
    public static String getJdbcUrl() {
        return buildJdbcUrl(getDatabaseName());
    }
}
