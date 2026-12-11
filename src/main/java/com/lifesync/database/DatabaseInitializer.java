package com.lifesync.database;

import java.sql.Connection;

public final class DatabaseInitializer {
    private DatabaseInitializer() {
    }

    public static void initialize() throws Exception {
        try (Connection connection = DatabaseConnection.getConnection()) {
            DatabaseSchema.createTables(connection);
        }
    }
}
