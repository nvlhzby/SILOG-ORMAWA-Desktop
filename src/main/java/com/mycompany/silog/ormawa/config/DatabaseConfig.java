package com.mycompany.silog.ormawa.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Kelas koneksi basis data berbasis berkas konfigurasi (db.properties).
 * Memprioritaskan berkas db.properties eksternal di direktori kerja proyek agar
 * aplikasi dapat dipindahkan ke komputer penguji tanpa perlu kompilasi ulang.
 */
public class DatabaseConfig {

    private static final String EXTERNAL_CONFIG_FILE = "db.properties";
    private static final String CLASSPATH_CONFIG_FILE = "/db.properties";

    private static String host;
    private static String port;
    private static String dbName;
    private static String username;
    private static String password;
    private static String params;
    private static String activeConfigSource;

    static {
        reloadConfig();
    }

    public static synchronized void reloadConfig() {
        Properties props = new Properties();
        File externalFile = new File(EXTERNAL_CONFIG_FILE);

        try {
            if (externalFile.exists() && externalFile.isFile()) {
                try (InputStream in = new FileInputStream(externalFile)) {
                    props.load(in);
                    activeConfigSource = externalFile.getAbsolutePath();
                }
            } else {
                try (InputStream in = DatabaseConfig.class.getResourceAsStream(CLASSPATH_CONFIG_FILE)) {
                    if (in == null) {
                        throw new IllegalStateException(
                                "Berkas konfigurasi db.properties tidak ditemukan di folder proyek maupun classpath.");
                    }
                    props.load(in);
                    activeConfigSource = "classpath:" + CLASSPATH_CONFIG_FILE;
                }
            }

            host = props.getProperty("db.host", "localhost").trim();
            port = props.getProperty("db.port", "3306").trim();
            dbName = props.getProperty("db.name", "silog_ormawa").trim();
            username = props.getProperty("db.username", "root").trim();
            password = props.getProperty("db.password", "");
            params = props.getProperty("db.params",
                    "useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta").trim();

            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException("Gagal memuat konfigurasi basis data: " + ex.getMessage(), ex);
        }
    }

    public static String getJdbcUrl() {
        String baseUrl = String.format("jdbc:mysql://%s:%s/%s", host, port, dbName);
        if (params != null && !params.isEmpty()) {
            return baseUrl + "?" + params;
        }
        return baseUrl;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getJdbcUrl(), username, password);
    }

    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException ex) {
            return false;
        }
    }

    public static String getDatabaseInfo() {
        return String.format("%s:%s/%s (user: %s)", host, port, dbName, username);
    }

    public static String getActiveConfigSource() {
        return activeConfigSource;
    }
}
