package com.masroofy.data;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseHelper {

    private static DatabaseHelper instance;
    private Connection connection;

    private static final String DB_URL = "jdbc:sqlite:masroofy.db";

    private DatabaseHelper() {
        try {
            connection = DriverManager.getConnection(DB_URL);
            enableForeignKeys();
            runSchema();
        } catch (Exception e) {
            throw new RuntimeException("Failed to open database", e);
        }
    }

    public static synchronized DatabaseHelper getInstance() {
        if (instance == null) {
            instance = new DatabaseHelper();
        }

        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void enableForeignKeys() throws Exception {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
    }

    private void runSchema() throws Exception {
        InputStream is = getClass()
                .getClassLoader()
                .getResourceAsStream("schema.sql");

        if (is == null) {
            throw new RuntimeException("schema.sql not found in src/main/resources.");
        }

        String sql = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))
                .lines()
                .collect(Collectors.joining("\n"));

        for (String statement : sql.split(";")) {
            String trimmed = statement.trim();

            if (!trimmed.isEmpty()) {
                try (Statement stmt = connection.createStatement()) {
                    stmt.execute(trimmed);
                }
            }
        }
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
                instance = null;
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to close database connection.", e);
        }
    }
}