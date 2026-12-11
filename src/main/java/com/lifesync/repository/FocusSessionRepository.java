
package com.lifesync.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.model.FocusSession;

public class FocusSessionRepository {

    public int startSession(Integer taskId, String startedAt)
            throws SQLException {

        String sql = """
            INSERT INTO focus_sessions
                (task_id, started_at, duration_minutes, completed)
            VALUES (?, ?, 0, 0)
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            if (taskId == null) {
                statement.setNull(1, Types.INTEGER);
            } else {
                statement.setInt(1, taskId);
            }

            statement.setString(2, startedAt);

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        throw new SQLException("Could not create focus session.");
    }

    public boolean finishSession(
            int sessionId,
            String endedAt,
            int durationMinutes,
            boolean completed) throws SQLException {

        if (sessionId <= 0) {
            throw new SQLException("Invalid focus session ID.");
        }

        if (durationMinutes < 0) {
            throw new SQLException("Duration cannot be negative.");
        }

        String sql = """
            UPDATE focus_sessions
            SET ended_at = ?,
                duration_minutes = ?,
                completed = ?
            WHERE id = ?
              AND ended_at IS NULL
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, endedAt);
            statement.setInt(2, durationMinutes);
            statement.setInt(3, completed ? 1 : 0);
            statement.setInt(4, sessionId);

            return statement.executeUpdate() > 0;
        }
    }

    public List<FocusSession> findRecentSessions(int limit)
            throws SQLException {

        if (limit < 1) {
            limit = 1;
        }

        String sql = """
            SELECT
                fs.id,
                COALESCE(t.title, 'No task linked') AS task_title,
                fs.started_at,
                fs.ended_at,
                fs.duration_minutes,
                fs.completed
            FROM focus_sessions fs
            LEFT JOIN tasks t ON fs.task_id = t.id
            ORDER BY fs.id DESC
            LIMIT ?
            """;

        List<FocusSession> sessions = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, limit);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    FocusSession session = new FocusSession(
                            result.getInt("id"),
                            result.getString("task_title"),
                            result.getString("started_at"),
                            result.getString("ended_at"),
                            result.getInt("duration_minutes"),
                            result.getInt("completed") == 1
                    );

                    sessions.add(session);
                }
            }
        }

        return sessions;
    }
}
