
package com.lifesync.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.lifesync.database.DatabaseConnection;

public class SettingsRepository {

    public String getSetting(String key, String defaultValue)
            throws SQLException {

        String sql = """
            SELECT setting_value
            FROM settings
            WHERE setting_key = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, key);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getString("setting_value");
                }
            }
        }

        return defaultValue;
    }

    public void saveSetting(String key, String value)
            throws SQLException {

        String sql = """
            INSERT INTO settings (setting_key, setting_value)
            VALUES (?, ?)
            ON CONFLICT(setting_key)
            DO UPDATE SET setting_value = excluded.setting_value
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, key);
            statement.setString(2, value);

            statement.executeUpdate();
        }
    }

    public void deleteSetting(String key) throws SQLException {

        String sql = """
            DELETE FROM settings
            WHERE setting_key = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, key);
            statement.executeUpdate();
        }
    }

    /**
     * Permanently removes every user record from every table.
     * Keeps the schema version and the chosen theme so the app still starts normally.
     */
    public void deleteAllData() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {

            try (var st = connection.createStatement()) {
                st.execute("PRAGMA foreign_keys = OFF");
            }

            java.util.List<String> tables = new java.util.ArrayList<>();
            try (var st = connection.createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT name FROM sqlite_master WHERE type = 'table' "
                         + "AND name NOT LIKE 'sqlite_%' AND name <> 'schema_version'")) {
                while (rs.next()) {
                    tables.add(rs.getString("name"));
                }
            }

            connection.setAutoCommit(false);
            try (var st = connection.createStatement()) {
                for (String table : tables) {
                    if (table.equals("settings")) {
                        st.executeUpdate("DELETE FROM settings WHERE setting_key <> 'theme'");
                    } else {
                        st.executeUpdate("DELETE FROM \"" + table.replace("\"", "\"\"") + "\"");
                    }
                }
                try (ResultSet rs = st.executeQuery(
                        "SELECT 1 FROM sqlite_master WHERE name = 'sqlite_sequence'")) {
                    if (rs.next()) {
                        st.executeUpdate("DELETE FROM sqlite_sequence");
                    }
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
                try (var st = connection.createStatement()) {
                    st.execute("PRAGMA foreign_keys = ON");
                }
            }
        }
    }
}
