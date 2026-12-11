
package com.lifesync.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.model.AnalyticsData;

public class AnalyticsRepository {

    public AnalyticsData getAnalytics(String range) throws SQLException {

        AnalyticsData data = new AnalyticsData();

        LocalDate today = LocalDate.now();
        LocalDate startDate;

        switch (range) {
            case "Last 7 Days" ->
                startDate = today.minusDays(6);

            case "Last 30 Days" ->
                startDate = today.minusDays(29);

            default ->
                startDate = null;
        }

        try (Connection connection = DatabaseConnection.getConnection()) {

            loadTaskStatistics(connection, data, startDate, today);
            loadFocusStatistics(connection, data, startDate, today);
            loadHabitStatistics(connection, data, startDate, today);
            loadMissedReminders(connection, data, startDate, today);

            LocalDate chartStart = startDate != null
                    ? startDate
                    : today.minusDays(6);

            loadDailyStatistics(
                    connection, data, chartStart, today
            );
        }

        return data;
    }

    private void loadTaskStatistics(
            Connection connection,
            AnalyticsData data,
            LocalDate startDate,
            LocalDate endDate) throws SQLException {

        String sql = """
            SELECT
                COUNT(*) AS total,
                SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed,
                SUM(CASE WHEN status = 'PENDING' THEN 1 ELSE 0 END) AS pending,
                SUM(CASE WHEN status = 'IN_PROGRESS' THEN 1 ELSE 0 END) AS in_progress,
                SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled
            FROM tasks
            WHERE (? IS NULL OR task_date >= ?)
              AND task_date <= ?
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1,
                    startDate == null ? null : startDate.toString());

            statement.setString(2,
                    startDate == null ? null : startDate.toString());

            statement.setString(3, endDate.toString());

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    int total = result.getInt("total");
                    int completed = result.getInt("completed");
                    int pending = result.getInt("pending");
                    int inProgress = result.getInt("in_progress");
                    int cancelled = result.getInt("cancelled");

                    data.setTotalTasks(total);
                    data.setCompletedTasks(completed);
                    data.setPendingTasks(pending);
                    data.setInProgressTasks(inProgress);
                    data.setCancelledTasks(cancelled);

                    int eligibleTasks = total - cancelled;

                    double rate = eligibleTasks > 0
                            ? (completed * 100.0) / eligibleTasks
                            : 0;

                    data.setCompletionRate(rate);
                }
            }
        }
    }

    private void loadFocusStatistics(
            Connection connection,
            AnalyticsData data,
            LocalDate startDate,
            LocalDate endDate) throws SQLException {

        String sql = """
            SELECT
                COUNT(*) AS total_sessions,
                SUM(CASE WHEN completed = 1 THEN 1 ELSE 0 END) AS completed_sessions,
                COALESCE(SUM(duration_minutes), 0) AS total_minutes
            FROM focus_sessions
            WHERE date(started_at) <= date(?)
              AND (? IS NULL OR date(started_at) >= date(?))
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, endDate.toString());

            statement.setString(2,
                    startDate == null ? null : startDate.toString());

            statement.setString(3,
                    startDate == null ? null : startDate.toString());

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    data.setTotalFocusSessions(
                            result.getInt("total_sessions"));

                    data.setCompletedFocusSessions(
                            result.getInt("completed_sessions"));

                    data.setTotalFocusMinutes(
                            result.getInt("total_minutes"));
                }
            }
        }
    }

    private void loadHabitStatistics(
            Connection connection,
            AnalyticsData data,
            LocalDate startDate,
            LocalDate endDate) throws SQLException {

        String habitSql = """
            SELECT COUNT(*) AS total
            FROM habits
            WHERE active = 1
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(habitSql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                data.setActiveHabits(result.getInt("total"));
            }
        }

        String logSql = """
            SELECT COALESCE(SUM(completed_count), 0) AS total
            FROM habit_logs
            WHERE log_date <= ?
              AND (? IS NULL OR log_date >= ?)
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(logSql)) {

            statement.setString(1, endDate.toString());

            statement.setString(2,
                    startDate == null ? null : startDate.toString());

            statement.setString(3,
                    startDate == null ? null : startDate.toString());

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    data.setHabitCompletions(result.getInt("total"));
                }
            }
        }
    }

    private void loadMissedReminders(
            Connection connection,
            AnalyticsData data,
            LocalDate startDate,
            LocalDate endDate) throws SQLException {

        String sql = """
            SELECT COUNT(*) AS total
            FROM reminders
            WHERE status = 'MISSED'
              AND date(remind_at) <= date(?)
              AND (? IS NULL OR date(remind_at) >= date(?))
            """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, endDate.toString());

            statement.setString(2,
                    startDate == null ? null : startDate.toString());

            statement.setString(3,
                    startDate == null ? null : startDate.toString());

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    data.setMissedReminders(result.getInt("total"));
                }
            }
        }
    }

    private void loadDailyStatistics(
            Connection connection,
            AnalyticsData data,
            LocalDate startDate,
            LocalDate endDate) throws SQLException {

        String sql = """
            SELECT
                task_date,
                COUNT(*) AS total,
                SUM(CASE WHEN status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed
            FROM tasks
            WHERE task_date >= ?
              AND task_date <= ?
            GROUP BY task_date
            ORDER BY task_date
            """;

        List<AnalyticsData.DailyStat> stats = new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, startDate.toString());
            statement.setString(2, endDate.toString());

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    stats.add(new AnalyticsData.DailyStat(
                            result.getString("task_date"),
                            result.getInt("completed"),
                            result.getInt("total")
                    ));
                }
            }
        }

        data.setDailyStats(stats);
    }
}
