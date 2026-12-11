
package com.lifesync.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.model.RecurringTask;
import com.lifesync.model.Task;
import com.lifesync.repository.RecurringTaskRepository;

public class RecurringTaskService {

    private final RecurringTaskRepository repository =
            new RecurringTaskRepository();

    // Generate all due occurrences
    public int generateDueTasks() throws SQLException {

        List<RecurringTask> recurringTasks = repository.findActive();

        int generatedCount = 0;
        LocalDate today = LocalDate.now();

        for (RecurringTask recurringTask : recurringTasks) {

            LocalDate occurrenceDate =
                    recurringTask.getNextOccurrence();

            while (occurrenceDate != null
                    && !occurrenceDate.isAfter(today)) {

                if (recurringTask.getEndDate() != null
                        && occurrenceDate.isAfter(
                                recurringTask.getEndDate())) {

                    recurringTask.setActive(false);
                    repository.update(recurringTask);
                    break;
                }

                boolean generated =
                        generateOccurrence(recurringTask, occurrenceDate);

                if (generated) {
                    generatedCount++;
                }

                occurrenceDate = calculateNextOccurrence(recurringTask);

                recurringTask.setNextOccurrence(occurrenceDate);

                if (recurringTask.getEndDate() != null
                        && occurrenceDate.isAfter(
                                recurringTask.getEndDate())) {

                    recurringTask.setActive(false);
                }

                repository.update(recurringTask);

                if (!recurringTask.isActive()) {
                    break;
                }
            }
        }

        return generatedCount;
    }

    // Generate one occurrence using a single database transaction
    private boolean generateOccurrence(
            RecurringTask recurringTask,
            LocalDate occurrenceDate) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                String checkSql = """
                    SELECT id FROM recurring_occurrences
                    WHERE recurring_task_id = ?
                    AND occurrence_date = ?
                    """;

                try (PreparedStatement checkStatement =
                             connection.prepareStatement(checkSql)) {

                    checkStatement.setInt(1, recurringTask.getId());
                    checkStatement.setString(2, occurrenceDate.toString());

                    try (ResultSet result = checkStatement.executeQuery()) {
                        if (result.next()) {
                            connection.commit();
                            return false;
                        }
                    }
                }

                String taskSql = """
                    INSERT INTO tasks (
                        title, description, task_date,
                        start_time, end_time, deadline,
                        priority, category, status, notes
                    )
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """;

                int taskId;

                try (PreparedStatement taskStatement =
                             connection.prepareStatement(taskSql)) {

                    taskStatement.setString(1, recurringTask.getTitle());
                    taskStatement.setString(2, recurringTask.getDescription());
                    taskStatement.setString(3, occurrenceDate.toString());
                    taskStatement.setString(4,
                            recurringTask.getStartTime() == null
                                    ? null
                                    : recurringTask.getStartTime().toString());
                    taskStatement.setString(5,
                            recurringTask.getEndTime() == null
                                    ? null
                                    : recurringTask.getEndTime().toString());

                    taskStatement.setString(6, null);
                    taskStatement.setString(7,
                            recurringTask.getPriority().name());
                    taskStatement.setString(8, recurringTask.getCategory());
                    taskStatement.setString(9, Task.Status.PENDING.name());
                    taskStatement.setString(10, "Generated from recurring task");

                    taskStatement.executeUpdate();
                }

                try (PreparedStatement idStatement =
                             connection.prepareStatement(
                                     "SELECT last_insert_rowid()");
                     ResultSet result = idStatement.executeQuery()) {

                    if (!result.next()) {
                        throw new SQLException("Could not retrieve task ID.");
                    }

                    taskId = result.getInt(1);
                }

                String occurrenceSql = """
                    INSERT INTO recurring_occurrences (
                        recurring_task_id, occurrence_date, task_id
                    )
                    VALUES (?, ?, ?)
                    """;

                try (PreparedStatement occurrenceStatement =
                             connection.prepareStatement(occurrenceSql)) {

                    occurrenceStatement.setInt(1, recurringTask.getId());
                    occurrenceStatement.setString(2, occurrenceDate.toString());
                    occurrenceStatement.setInt(3, taskId);

                    occurrenceStatement.executeUpdate();
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // Calculate the next occurrence date
    private LocalDate calculateNextOccurrence(
            RecurringTask recurringTask) {

        LocalDate current = recurringTask.getNextOccurrence();
        int interval = recurringTask.getIntervalValue();

        return switch (recurringTask.getRecurrenceType()) {
            case DAILY -> current.plusDays(interval);
            case WEEKLY -> current.plusWeeks(interval);
            case MONTHLY -> current.plusMonths(interval);
        };
    }

    // Activate or deactivate a recurring task
    public boolean setActive(int id, boolean active)
            throws SQLException {

        var optionalTask = repository.findById(id);

        if (optionalTask.isEmpty()) {
            return false;
        }

        RecurringTask task = optionalTask.get();
        task.setActive(active);

        return repository.update(task);
    }

    // Delete a recurring task
    public boolean delete(int id) throws SQLException {
        return repository.delete(id);
    }
}