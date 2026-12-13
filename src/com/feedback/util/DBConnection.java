package com.feedback.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Manages JDBC configuration loading, MySQL connections, and SHA-256 password hashing.
 */
public final class DBConnection {
    private static final String CONFIG_PATH = "config/db.properties";
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/student_feedback_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";
    private static final String DEFAULT_DRIVER = "com.mysql.cj.jdbc.Driver";

    private DBConnection() {
    }

    public static synchronized Properties loadProperties() {
        Properties props = new Properties();
        props.setProperty("db.url", DEFAULT_URL);
        props.setProperty("db.username", DEFAULT_USER);
        props.setProperty("db.password", DEFAULT_PASSWORD);
        props.setProperty("db.driver", DEFAULT_DRIVER);

        File file = new File(CONFIG_PATH);
        if (file.exists()) {
            try (FileInputStream fis = new FileInputStream(file)) {
                props.load(fis);
            } catch (IOException ignored) {
                // Fall back to defaults if config file cannot be read.
            }
        }
        return props;
    }

    public static synchronized void saveProperties(String url, String username, String password) throws IOException {
        Properties props = loadProperties();
        props.setProperty("db.url", url.trim());
        props.setProperty("db.username", username.trim());
        props.setProperty("db.password", password);

        File file = new File(CONFIG_PATH);
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        try (FileOutputStream fos = new FileOutputStream(file)) {
            props.store(fos, "MySQL Database Configuration");
        }
    }

    public static Connection getConnection() throws SQLException {
        Properties props = loadProperties();
        String driver = props.getProperty("db.driver", DEFAULT_DRIVER);
        String url = props.getProperty("db.url", DEFAULT_URL);
        String username = props.getProperty("db.username", DEFAULT_USER);
        String password = props.getProperty("db.password", DEFAULT_PASSWORD);

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC Driver (" + driver + ") not found. Place mysql-connector-j-*.jar in the lib/ folder.", e);
        }

        return DriverManager.getConnection(url, username, password);
    }

    public static void testConnection(String url, String username, String password) throws SQLException {
        Properties props = loadProperties();
        String driver = props.getProperty("db.driver", DEFAULT_DRIVER);
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "MySQL JDBC Driver (" + driver + ") not found. Place mysql-connector-j-*.jar in the lib/ folder.", e);
        }
        try (Connection conn = DriverManager.getConnection(url.trim(), username.trim(), password)) {
            if (conn == null || conn.isClosed()) {
                throw new SQLException("Unable to establish an active MySQL connection.");
            }
        }
    }

    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", e);
        }
    }
}
