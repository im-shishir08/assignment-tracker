
package com.lifesync.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.model.RecurringTask;
import com.lifesync.model.Task;

public class RecurringTaskRepository {

    public int save(RecurringTask task) throws SQLException {

        String sql = """
            INSERT INTO recurring_tasks (
                title, description, recurrence_type,
                interval_value, start_date, end_date,
                next_occurrence, start_time, end_time,
                priority, category, active
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setString(3, task.getRecurrenceType().name());
            statement.setInt(4, task.getIntervalValue());
            statement.setString(5, task.getStartDate().toString());
            statement.setString(6,
                    task.getEndDate() == null ? null : task.getEndDate().toString());
            statement.setString(7, task.getNextOccurrence().toString());
            statement.setString(8,
                    task.getStartTime() == null ? null : task.getStartTime().toString());
            statement.setString(9,
                    task.getEndTime() == null ? null : task.getEndTime().toString());
            statement.setString(10, task.getPriority().name());
            statement.setString(11, task.getCategory());
            statement.setInt(12, task.isActive() ? 1 : 0);

            statement.executeUpdate();

            try (Statement idStatement = connection.createStatement();
                 ResultSet result = idStatement.executeQuery(
                         "SELECT last_insert_rowid()")) {

                if (result.next()) {
                    int id = result.getInt(1);
                    task.setId(id);
                    return id;
                }
            }
        }

        throw new SQLException("Could not retrieve recurring task ID.");
    }

    public List<RecurringTask> findAll() throws SQLException {

        String sql = "SELECT * FROM recurring_tasks ORDER BY start_date";

        List<RecurringTask> tasks = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                tasks.add(mapResultSetToTask(result));
            }
        }

        return tasks;
    }

    public List<RecurringTask> findActive() throws SQLException {

        String sql = """
            SELECT * FROM recurring_tasks
            WHERE active = 1
            ORDER BY next_occurrence
            """;

        List<RecurringTask> tasks = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                tasks.add(mapResultSetToTask(result));
            }
        }

        return tasks;
    }

    public Optional<RecurringTask> findById(int id) throws SQLException {

        String sql = "SELECT * FROM recurring_tasks WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapResultSetToTask(result));
                }
            }
        }

        return Optional.empty();
    }

    public boolean update(RecurringTask task) throws SQLException {

        String sql = """
            UPDATE recurring_tasks SET
                title = ?,
                description = ?,
                recurrence_type = ?,
                interval_value = ?,
                start_date = ?,
                end_date = ?,
                next_occurrence = ?,
                start_time = ?,
                end_time = ?,
                priority = ?,
                category = ?,
                active = ?
            WHERE id = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setString(3, task.getRecurrenceType().name());
            statement.setInt(4, task.getIntervalValue());
            statement.setString(5, task.getStartDate().toString());
            statement.setString(6,
                    task.getEndDate() == null ? null : task.getEndDate().toString());
            statement.setString(7, task.getNextOccurrence().toString());
            statement.setString(8,
                    task.getStartTime() == null ? null : task.getStartTime().toString());
            statement.setString(9,
                    task.getEndTime() == null ? null : task.getEndTime().toString());
            statement.setString(10, task.getPriority().name());
            statement.setString(11, task.getCategory());
            statement.setInt(12, task.isActive() ? 1 : 0);
            statement.setInt(13, task.getId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM recurring_tasks WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;
        }
    }

    private RecurringTask mapResultSetToTask(ResultSet result)
            throws SQLException {

        String endDate = result.getString("end_date");
        String startTime = result.getString("start_time");
        String endTime = result.getString("end_time");

        RecurringTask task = new RecurringTask(
                result.getString("title"),
                result.getString("description"),
                RecurringTask.RecurrenceType.valueOf(
                        result.getString("recurrence_type")),
                result.getInt("interval_value"),
                LocalDate.parse(result.getString("start_date")),
                endDate == null ? null : LocalDate.parse(endDate),
                startTime == null ? null : LocalTime.parse(startTime),
                endTime == null ? null : LocalTime.parse(endTime),
                Task.Priority.valueOf(result.getString("priority")),
                result.getString("category")
        );

        task.setId(result.getInt("id"));
        task.setNextOccurrence(
                LocalDate.parse(result.getString("next_occurrence")));
        task.setActive(result.getInt("active") == 1);

        return task;
    }
}
