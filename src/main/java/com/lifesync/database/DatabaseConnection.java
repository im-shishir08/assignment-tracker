package com.lifesync.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class DatabaseConnection {
    private static final String DB_DIRECTORY = "data";
    private static final String DB_FILE = "lifesync.db";
    private static final String URL;

    static {
        try {
            Path directory = Path.of(DB_DIRECTORY);
            Files.createDirectories(directory);
            URL = "jdbc:sqlite:" + directory.resolve(DB_FILE).toAbsolutePath();
            Class.forName("org.sqlite.JDBC");
        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(URL);
        try (var statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }
}
