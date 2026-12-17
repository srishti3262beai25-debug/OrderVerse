package com.restaurant.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages MySQL JDBC connections using credentials stored in config/db.properties.
 */
public class DatabaseConnection {
    private static final String CONFIG_PATH = "config/db.properties";
    private static String dbUrl;
    private static String dbUser;
    private static String dbPassword;
    private static boolean configLoaded = false;

    static {
        loadConfig();
    }

    private static void loadConfig() {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
            props.load(fis);
            dbUrl = props.getProperty("db.url");
            dbUser = props.getProperty("db.user");
            dbPassword = props.getProperty("db.password");
            Class.forName("com.mysql.cj.jdbc.Driver");
            configLoaded = true;
        } catch (IOException e) {
            System.out.println("[Database Error] Could not read " + CONFIG_PATH + ": " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("[Database Error] MySQL JDBC Driver not found in lib/.");
        }
    }

    public static Connection getConnection() throws SQLException {
        if (!configLoaded || dbUrl == null || dbUser == null) {
            throw new SQLException("Database configuration is missing or invalid.");
        }
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.out.println("[Database Warning] Connection failed: " + e.getMessage());
            return false;
        }
    }
}