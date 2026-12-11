package com.lifesync.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.model.Task;

public class TaskRepository {

    // Save a new task
    public int save(Task task) throws SQLException {

        String sql = """
            INSERT INTO tasks (
                title, description, task_date,
                start_time, end_time, deadline,
                priority, category, status, notes
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setString(3, task.getTaskDate().toString());
            statement.setString(4, task.getStartTime() == null ? null : task.getStartTime().toString());
            statement.setString(5, task.getEndTime() == null ? null : task.getEndTime().toString());
            statement.setString(6, task.getDeadline() == null ? null : task.getDeadline().toString());
            statement.setString(7, task.getPriority().name());
            statement.setString(8, task.getCategory());
            statement.setString(9, task.getStatus().name());
            statement.setString(10, task.getNotes());

            statement.executeUpdate();

            try (Statement idStatement = connection.createStatement();
                 ResultSet result = idStatement.executeQuery("SELECT last_insert_rowid()")) {

                if (result.next()) {
                    int id = result.getInt(1);
                    task.setId(id);
                    return id;
                }
            }
        }

        throw new SQLException("Could not retrieve generated task ID.");
    }

    // Update an existing task
    public boolean update(Task task) throws SQLException {

        String sql = """
            UPDATE tasks SET
                title = ?, description = ?, task_date = ?,
                start_time = ?, end_time = ?, deadline = ?,
                priority = ?, category = ?, status = ?, notes = ?
            WHERE id = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, task.getTitle());
            statement.setString(2, task.getDescription());
            statement.setString(3, task.getTaskDate().toString());
            statement.setString(4, task.getStartTime() == null ? null : task.getStartTime().toString());
            statement.setString(5, task.getEndTime() == null ? null : task.getEndTime().toString());
            statement.setString(6, task.getDeadline() == null ? null : task.getDeadline().toString());
            statement.setString(7, task.getPriority().name());
            statement.setString(8, task.getCategory());
            statement.setString(9, task.getStatus().name());
            statement.setString(10, task.getNotes());
            statement.setInt(11, task.getId());

            return statement.executeUpdate() > 0;
        }
    }

    // Delete a task
    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM tasks WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;
        }
    }

    // Find all tasks
    public List<Task> findAll() throws SQLException {

        String sql = "SELECT * FROM tasks ORDER BY task_date, start_time";

        List<Task> tasks = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                tasks.add(mapResultSetToTask(result));
            }
        }

        return tasks;
    }

    // Find a task by its ID
    public Optional<Task> findById(int id) throws SQLException {

        String sql = "SELECT * FROM tasks WHERE id = ?";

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

    // Search tasks by title
    public List<Task> search(String keyword) throws SQLException {

        String sql = "SELECT * FROM tasks WHERE title LIKE ? ORDER BY task_date";

        List<Task> tasks = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + keyword + "%");

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    tasks.add(mapResultSetToTask(result));
                }
            }
        }

        return tasks;
    }

    // Convert database row into a Task object
    private Task mapResultSetToTask(ResultSet result) throws SQLException {

        String startTime = result.getString("start_time");
        String endTime = result.getString("end_time");
        String deadline = result.getString("deadline");

        Task task = new Task(
            result.getString("title"),
            result.getString("description"),
            LocalDate.parse(result.getString("task_date")),
            startTime == null ? null : LocalTime.parse(startTime),
            endTime == null ? null : LocalTime.parse(endTime),
            deadline == null ? null : LocalDateTime.parse(deadline),
            Task.Priority.valueOf(result.getString("priority")),
            result.getString("category"),
            Task.Status.valueOf(result.getString("status")),
            result.getString("notes")
        );

        task.setId(result.getInt("id"));

        return task;
    }
}
