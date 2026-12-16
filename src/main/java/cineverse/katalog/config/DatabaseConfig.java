package cineverse.katalog.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConfig {

    private static final String CONFIG_FILE = "db_config.properties";

    private static String host = "localhost";
    private static String port = "3306";
    private static String databaseName = "db_katalog_film";
    private static String username = "root";
    private static String password = "";
    private static volatile boolean lastConnectionHealthy = true;
    private static volatile String lastErrorMessage = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
        }
        loadSavedProperties();
    }

    private DatabaseConfig() {
    }

    public static void loadSavedProperties() {
        File f = new File(CONFIG_FILE);
        if (!f.exists()) {
            return;
        }
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(f)) {
            props.load(fis);
            host = props.getProperty("db.host", host).trim();
            port = props.getProperty("db.port", port).trim();
            databaseName = props.getProperty("db.name", databaseName).trim();
            username = props.getProperty("db.user", username).trim();
            password = props.getProperty("db.password", password);
        } catch (IOException ignored) {
        }
    }

    public static String sanitizeDatabaseName(String raw) {
        if (raw == null) {
            return "db_katalog_film";
        }
        String clean = raw.trim().replaceAll("[^a-zA-Z0-9_]", "");
        return clean.isEmpty() ? "db_katalog_film" : clean;
    }

    public static void applyRuntimeProperties(String newHost, String newPort, String newDbName, String newUser, String newPass) {
        host = (newHost == null || newHost.isBlank()) ? "localhost" : newHost.trim();
        port = (newPort == null || newPort.isBlank()) ? "3306" : newPort.trim();
        databaseName = sanitizeDatabaseName(newDbName);
        username = (newUser == null || newUser.isBlank()) ? "root" : newUser.trim();
        password = newPass == null ? "" : newPass;
    }

    public static void persistCurrentProperties() {
        Properties props = new Properties();
        props.setProperty("db.host", host);
        props.setProperty("db.port", port);
        props.setProperty("db.name", databaseName);
        props.setProperty("db.user", username);
        props.setProperty("db.password", password);
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            props.store(fos, null);
        } catch (IOException ignored) {
        }
    }

    public static void saveProperties(String newHost, String newPort, String newDbName, String newUser, String newPass) {
        applyRuntimeProperties(newHost, newPort, newDbName, newUser, newPass);
        persistCurrentProperties();
    }

    public static Connection getServerConnection() throws SQLException {
        String url = String.format(
                "jdbc:mysql://%s:%s/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8&connectTimeout=4000&socketTimeout=10000",
                host, port
        );
        try {
            Connection conn = DriverManager.getConnection(url, username, password);
            markHealthy();
            return conn;
        } catch (SQLException ex) {
            markUnhealthy(ex.getMessage());
            throw ex;
        }
    }

    public static Connection getConnection() throws SQLException {
        String url = String.format(
                "jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8&connectTimeout=4000&socketTimeout=10000",
                host, port, databaseName
        );
        try {
            Connection conn = DriverManager.getConnection(url, username, password);
            markHealthy();
            return conn;
        } catch (SQLException ex) {
            markUnhealthy(ex.getMessage());
            throw ex;
        }
    }

    public static boolean pingDatabase() {
        try (Connection conn = getConnection()) {
            boolean valid = conn.isValid(2);
            if (valid) {
                markHealthy();
            } else {
                markUnhealthy("Koneksi MySQL tidak merespons.");
            }
            return valid;
        } catch (SQLException ex) {
            markUnhealthy(ex.getMessage());
            return false;
        }
    }

    public static void markHealthy() {
        lastConnectionHealthy = true;
        lastErrorMessage = "";
    }

    public static void markUnhealthy(String reason) {
        lastConnectionHealthy = false;
        lastErrorMessage = reason == null ? "Gagal terhubung ke MySQL." : reason;
    }

    public static boolean isConnectionHealthy() {
        return lastConnectionHealthy;
    }

    public static String getLastErrorMessage() {
        return lastErrorMessage;
    }

    public static String getConnectionSummary() {
        return String.format("%s @ %s:%s", databaseName, host, port);
    }

    public static String getHost() {
        return host;
    }

    public static String getPort() {
        return port;
    }

    public static String getDatabaseName() {
        return databaseName;
    }

    public static String getUsername() {
        return username;
    }

    public static String getPassword() {
        return password;
    }
}
