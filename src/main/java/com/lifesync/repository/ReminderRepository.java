
package com.lifesync.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.model.Reminder;

public class ReminderRepository {

    public int save(Reminder reminder) throws SQLException {

        String sql = """
            INSERT INTO reminders
            (title, description, remind_at, related_task_id,
             lead_minutes, enabled, status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, reminder.getTitle());
            statement.setString(2, reminder.getDescription());
            statement.setString(3, reminder.getRemindAt().toString());

            if (reminder.getRelatedTaskId() == null) {
                statement.setNull(4, Types.INTEGER);
            } else {
                statement.setInt(4, reminder.getRelatedTaskId());
            }

            statement.setInt(5, reminder.getLeadMinutes());
            statement.setInt(6, reminder.isEnabled() ? 1 : 0);
            statement.setString(7, reminder.getStatus().name());

            statement.executeUpdate();

            try (Statement idStatement = connection.createStatement();
                 ResultSet rs = idStatement.executeQuery("SELECT last_insert_rowid()")) {

                if (rs.next()) {
                    int id = rs.getInt(1);
                    reminder.setId(id);
                    return id;
                }
            }
        }

        throw new SQLException("Failed to save reminder.");
    }

    public boolean update(Reminder reminder) throws SQLException {

        String sql = """
            UPDATE reminders
            SET title = ?, description = ?, remind_at = ?,
                related_task_id = ?, lead_minutes = ?,
                enabled = ?, status = ?, delivered_at = ?,
                acknowledged_at = ?
            WHERE id = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, reminder.getTitle());
            statement.setString(2, reminder.getDescription());
            statement.setString(3, reminder.getRemindAt().toString());

            if (reminder.getRelatedTaskId() == null) {
                statement.setNull(4, Types.INTEGER);
            } else {
                statement.setInt(4, reminder.getRelatedTaskId());
            }

            statement.setInt(5, reminder.getLeadMinutes());
            statement.setInt(6, reminder.isEnabled() ? 1 : 0);
            statement.setString(7, reminder.getStatus().name());

            statement.setString(8, reminder.getDeliveredAt() == null
                    ? null : reminder.getDeliveredAt().toString());

            statement.setString(9, reminder.getAcknowledgedAt() == null
                    ? null : reminder.getAcknowledgedAt().toString());

            statement.setInt(10, reminder.getId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM reminders WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        }
    }

    public List<Reminder> findAll() throws SQLException {

        List<Reminder> reminders = new ArrayList<>();

        String sql = "SELECT * FROM reminders ORDER BY remind_at";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                reminders.add(mapReminder(rs));
            }
        }

        return reminders;
    }

    public Optional<Reminder> findById(int id) throws SQLException {

        String sql = "SELECT * FROM reminders WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapReminder(rs));
                }
            }
        }

        return Optional.empty();
    }

    private Reminder mapReminder(ResultSet rs) throws SQLException {

        String relatedTask = rs.getString("related_task_id");

        Reminder reminder = new Reminder(
                rs.getString("title"),
                rs.getString("description"),
                LocalDateTime.parse(rs.getString("remind_at")),
                relatedTask == null ? null : Integer.parseInt(relatedTask),
                rs.getInt("lead_minutes")
        );

        reminder.setId(rs.getInt("id"));
        reminder.setEnabled(rs.getInt("enabled") == 1);
        reminder.setStatus(Reminder.Status.valueOf(rs.getString("status")));

        String delivered = rs.getString("delivered_at");
        if (delivered != null) {
            reminder.setDeliveredAt(LocalDateTime.parse(delivered));
        }

        String acknowledged = rs.getString("acknowledged_at");
        if (acknowledged != null) {
            reminder.setAcknowledgedAt(LocalDateTime.parse(acknowledged));
        }

        return reminder;
    }
}
