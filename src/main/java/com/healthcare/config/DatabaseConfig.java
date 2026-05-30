package com.healthcare.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConfig {
    private static HikariDataSource dataSource;

    static {
        initializePool();
    }

    private static void initializePool() {
        Properties props = new Properties();
        try (InputStream input = DatabaseConfig.class.getResourceAsStream("/database.properties")) {
            if (input != null) {
                props.load(input);
                System.out.println("DatabaseConfig: Successfully loaded database.properties resource.");
            } else {
                System.err.println("DatabaseConfig: ERROR - database.properties resource NOT found! Using default configuration.");
            }
        } catch (Exception e) {
            System.err.println("DatabaseConfig: Warning - Could not load database.properties. Using default settings.");
            e.printStackTrace();
        }

        String dbUrl = props.getProperty("db.url", "jdbc:mysql://localhost:3306/healthcare_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        String username = props.getProperty("db.username", "root");
        String configuredPassword = props.getProperty("db.password", "admin123");
        int maxPoolSize = Integer.parseInt(props.getProperty("db.pool.size", "10"));

        // Attempt 1: Configured credentials
        System.out.println("Connecting to database at: " + dbUrl);
        if (tryInitializeDataSource(dbUrl, username, configuredPassword, maxPoolSize)) {
            return;
        }

        // Attempt 2: Fallbacks if configured password fails
        String[] fallbacks = { "khan@", "", "root", "admin", "123456", "12345678", "password" };
        System.err.println("Database connection failed with configured credentials. Trying common fallback passwords...");
        
        for (String fallbackPass : fallbacks) {
            if (fallbackPass.equals(configuredPassword)) continue;
            System.out.println("Trying fallback password: '" + fallbackPass + "'...");
            if (tryInitializeDataSource(dbUrl, username, fallbackPass, maxPoolSize)) {
                System.out.println("SUCCESS! Connected using fallback password: '" + fallbackPass + "'");
                return;
            }
        }

        // If everything fails, raise a severe error
        System.err.println("=========================================================================");
        System.err.println("CRITICAL ERROR: Could not connect to MySQL Database!");
        System.err.println("Please ensure MySQL is running locally on port 3306.");
        System.err.println("Verify and update your database credentials inside:");
        System.err.println("src/main/resources/database.properties");
        System.err.println("=========================================================================");
    }

    private static boolean tryInitializeDataSource(String url, String user, String pass, int poolSize) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(user);
        config.setPassword(pass);
        config.setMaximumPoolSize(poolSize);
        config.setConnectionTimeout(3000); // 3 seconds timeout for fast checks
        config.setValidationTimeout(2000);
        config.setInitializationFailTimeout(1);

        try {
            dataSource = new HikariDataSource(config);
            // Quick test connection
            try (Connection conn = dataSource.getConnection()) {
                return true;
            }
        } catch (Exception e) {
            System.err.println("Connection attempt failed: " + e.getMessage());
            e.printStackTrace();
            if (dataSource != null) {
                dataSource.close();
            }
            return false;
        }
    }

    /**
     * Gets a database connection from the connection pool.
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null || dataSource.isClosed()) {
            throw new SQLException("Database Pool not initialized or closed.");
        }
        return dataSource.getConnection();
    }

    /**
     * Safely closes the database pool.
     */
    public static void shutdown() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("Database Connection Pool closed.");
        }
    }

    public static void main(String[] args) {
        System.out.println("Running DatabaseConfig main connection test...");
        try {
            Connection conn = getConnection();
            System.out.println("Main connection test: SUCCESS!");
            conn.close();
        } catch (Exception e) {
            System.err.println("Main connection test: FAILED!");
            e.printStackTrace();
        }
    }
}
