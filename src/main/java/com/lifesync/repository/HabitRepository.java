
package com.lifesync.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.model.Habit;

public class HabitRepository {

    // Save a new habit
    public int save(Habit habit) throws SQLException {

        String sql = """
            INSERT INTO habits (
                name, description, frequency, target_count, active
            )
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setHabitParameters(statement, habit);

            statement.executeUpdate();

            try (Statement idStatement = connection.createStatement();
                 ResultSet result = idStatement.executeQuery(
                         "SELECT last_insert_rowid()")) {

                if (result.next()) {
                    int id = result.getInt(1);
                    habit.setId(id);
                    return id;
                }
            }
        }

        throw new SQLException("Could not retrieve generated habit ID.");
    }

    // Update an existing habit
    public boolean update(Habit habit) throws SQLException {

        String sql = """
            UPDATE habits SET
                name = ?,
                description = ?,
                frequency = ?,
                target_count = ?,
                active = ?
            WHERE id = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setHabitParameters(statement, habit);
            statement.setInt(6, habit.getId());

            return statement.executeUpdate() > 0;
        }
    }

    // Delete a habit and its logs
    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM habits WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;
        }
    }

    // Find all habits
    public List<Habit> findAll() throws SQLException {

        String sql = "SELECT * FROM habits ORDER BY id DESC";

        List<Habit> habits = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                habits.add(mapResultSetToHabit(result));
            }
        }

        return habits;
    }

    // Find active habits
    public List<Habit> findActive() throws SQLException {

        String sql = "SELECT * FROM habits WHERE active = 1 ORDER BY id DESC";

        List<Habit> habits = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                habits.add(mapResultSetToHabit(result));
            }
        }

        return habits;
    }

    // Find habit by ID
    public Optional<Habit> findById(int id) throws SQLException {

        String sql = "SELECT * FROM habits WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapResultSetToHabit(result));
                }
            }
        }

        return Optional.empty();
    }

    // Save or update daily completion log
    public void saveDailyLog(
            int habitId,
            LocalDate date,
            int completedCount,
            String note) throws SQLException {

        String sql = """
            INSERT INTO habit_logs (
                habit_id, log_date, completed_count, note
            )
            VALUES (?, ?, ?, ?)
            ON CONFLICT(habit_id, log_date)
            DO UPDATE SET
                completed_count = excluded.completed_count,
                note = excluded.note
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, habitId);
            statement.setString(2, date.toString());
            statement.setInt(3, completedCount);
            statement.setString(4, note);

            statement.executeUpdate();
        }
    }

    // Get completion count for a particular day
    public int getDailyCompletionCount(
            int habitId,
            LocalDate date) throws SQLException {

        String sql = """
            SELECT completed_count
            FROM habit_logs
            WHERE habit_id = ? AND log_date = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, habitId);
            statement.setString(2, date.toString());

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("completed_count");
                }
            }
        }

        return 0;
    }

    // Get all logs for a habit
    public List<LocalDate> getCompletionHistory(
            int habitId) throws SQLException {

        String sql = """
            SELECT log_date
            FROM habit_logs
            WHERE habit_id = ? AND completed_count > 0
            ORDER BY log_date DESC
            """;

        List<LocalDate> dates = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, habitId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    dates.add(LocalDate.parse(result.getString("log_date")));
                }
            }
        }

        return dates;
    }

    // Get all logs for a habit
    public List<HabitLog> getAllLogs(int habitId) throws SQLException {

        String sql = """
            SELECT * FROM habit_logs
            WHERE habit_id = ?
            ORDER BY log_date DESC
            """;

        List<HabitLog> logs = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, habitId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    logs.add(new HabitLog(
                            result.getInt("id"),
                            result.getInt("habit_id"),
                            LocalDate.parse(result.getString("log_date")),
                            result.getInt("completed_count"),
                            result.getString("note")
                    ));
                }
            }
        }

        return logs;
    }

    // Set habit parameters
    private void setHabitParameters(
            PreparedStatement statement,
            Habit habit) throws SQLException {

        statement.setString(1, habit.getName());
        statement.setString(2, habit.getDescription());
        statement.setString(3, habit.getFrequency().name());
        statement.setInt(4, habit.getTargetCount());
        statement.setInt(5, habit.isActive() ? 1 : 0);
    }

    // Convert database row to Habit
    private Habit mapResultSetToHabit(ResultSet result)
            throws SQLException {

        Habit habit = new Habit(
                result.getString("name"),
                result.getString("description"),
                Habit.Frequency.valueOf(result.getString("frequency")),
                result.getInt("target_count")
        );

        habit.setId(result.getInt("id"));
        habit.setActive(result.getInt("active") == 1);

        return habit;
    }

    // Habit log data model
    public static class HabitLog {

        private final int id;
        private final int habitId;
        private final LocalDate logDate;
        private final int completedCount;
        private final String note;

        public HabitLog(
                int id,
                int habitId,
                LocalDate logDate,
                int completedCount,
                String note) {

            this.id = id;
            this.habitId = habitId;
            this.logDate = logDate;
            this.completedCount = completedCount;
            this.note = note;
        }

        public int getId() {
            return id;
        }

        public int getHabitId() {
            return habitId;
        }

        public LocalDate getLogDate() {
            return logDate;
        }

        public int getCompletedCount() {
            return completedCount;
        }

        public String getNote() {
            return note;
        }
    }
}
