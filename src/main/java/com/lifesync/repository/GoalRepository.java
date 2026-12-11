
package com.lifesync.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.model.Goal;
import com.lifesync.model.Milestone;

public class GoalRepository {

    // ==================== GOALS ====================

    public void save(Goal goal) throws SQLException {

        String sql = """
            INSERT INTO goals
            (title, description, category, priority,
             start_date, target_date, status)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, goal.getTitle());
            statement.setString(2, goal.getDescription());
            statement.setString(3, goal.getCategory());
            statement.setString(4, goal.getPriority().name());
            statement.setString(5, goal.getStartDate().toString());

            if (goal.getTargetDate() != null) {
                statement.setString(6, goal.getTargetDate().toString());
            } else {
                statement.setNull(6, Types.VARCHAR);
            }

            statement.setString(7, goal.getStatus().name());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    goal.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<Goal> findAll() throws SQLException {

        List<Goal> goals = new ArrayList<>();

        String sql = "SELECT * FROM goals ORDER BY id DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                goals.add(mapGoal(result));
            }
        }

        return goals;
    }

    public Optional<Goal> findById(int id) throws SQLException {

        String sql = "SELECT * FROM goals WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(mapGoal(result));
                }
            }
        }

        return Optional.empty();
    }

    public void update(Goal goal) throws SQLException {

        String sql = """
            UPDATE goals
            SET title = ?, description = ?, category = ?,
                priority = ?, start_date = ?, target_date = ?,
                status = ?
            WHERE id = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, goal.getTitle());
            statement.setString(2, goal.getDescription());
            statement.setString(3, goal.getCategory());
            statement.setString(4, goal.getPriority().name());
            statement.setString(5, goal.getStartDate().toString());

            if (goal.getTargetDate() != null) {
                statement.setString(6, goal.getTargetDate().toString());
            } else {
                statement.setNull(6, Types.VARCHAR);
            }

            statement.setString(7, goal.getStatus().name());
            statement.setInt(8, goal.getId());

            statement.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {

        String sql = "DELETE FROM goals WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private Goal mapGoal(ResultSet result) throws SQLException {

        Goal goal = new Goal(
                result.getString("title"),
                result.getString("description"),
                result.getString("category"),
                Goal.Priority.valueOf(result.getString("priority")),
                LocalDate.parse(result.getString("start_date")),
                result.getString("target_date") == null
                        ? null
                        : LocalDate.parse(result.getString("target_date"))
        );

        goal.setId(result.getInt("id"));
        goal.setStatus(Goal.Status.valueOf(result.getString("status")));

        return goal;
    }

    // ==================== MILESTONES ====================

    public void saveMilestone(Milestone milestone) throws SQLException {

        String sql = """
            INSERT INTO milestones
            (goal_id, title, deadline, completed, completed_at, sort_order)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, milestone.getGoalId());
            statement.setString(2, milestone.getTitle());

            if (milestone.getDeadline() != null) {
                statement.setString(3, milestone.getDeadline().toString());
            } else {
                statement.setNull(3, Types.VARCHAR);
            }

            statement.setInt(4, milestone.isCompleted() ? 1 : 0);

            if (milestone.getCompletedAt() != null) {
                statement.setString(5, milestone.getCompletedAt().toString());
            } else {
                statement.setNull(5, Types.VARCHAR);
            }

            statement.setInt(6, milestone.getSortOrder());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    milestone.setId(keys.getInt(1));
                }
            }
        }
    }

    public List<Milestone> findMilestonesByGoalId(int goalId)
            throws SQLException {

        List<Milestone> milestones = new ArrayList<>();

        String sql = """
            SELECT * FROM milestones
            WHERE goal_id = ?
            ORDER BY sort_order ASC, id ASC
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, goalId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    milestones.add(mapMilestone(result));
                }
            }
        }

        return milestones;
    }

    public void updateMilestone(Milestone milestone) throws SQLException {

        String sql = """
            UPDATE milestones
            SET title = ?, deadline = ?, completed = ?,
                completed_at = ?, sort_order = ?
            WHERE id = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, milestone.getTitle());

            if (milestone.getDeadline() != null) {
                statement.setString(2, milestone.getDeadline().toString());
            } else {
                statement.setNull(2, Types.VARCHAR);
            }

            statement.setInt(3, milestone.isCompleted() ? 1 : 0);

            if (milestone.getCompletedAt() != null) {
                statement.setString(4, milestone.getCompletedAt().toString());
            } else {
                statement.setNull(4, Types.VARCHAR);
            }

            statement.setInt(5, milestone.getSortOrder());
            statement.setInt(6, milestone.getId());

            statement.executeUpdate();
        }
    }

    public void toggleMilestoneCompletion(int milestoneId, boolean completed)
            throws SQLException {

        String sql = """
            UPDATE milestones
            SET completed = ?, completed_at = ?
            WHERE id = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, completed ? 1 : 0);

            if (completed) {
                statement.setString(2, LocalDateTime.now().toString());
            } else {
                statement.setNull(2, Types.VARCHAR);
            }

            statement.setInt(3, milestoneId);
            statement.executeUpdate();
        }
    }

    public void deleteMilestone(int id) throws SQLException {

        String sql = "DELETE FROM milestones WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    private Milestone mapMilestone(ResultSet result) throws SQLException {

        Milestone milestone = new Milestone(
                result.getInt("goal_id"),
                result.getString("title"),
                result.getString("deadline") == null
                        ? null
                        : LocalDate.parse(result.getString("deadline")),
                result.getInt("sort_order")
        );

        milestone.setId(result.getInt("id"));
        milestone.setCompleted(result.getInt("completed") == 1);

        String completedAt = result.getString("completed_at");

        if (completedAt != null) {
            milestone.setCompletedAt(LocalDateTime.parse(completedAt));
        }

        return milestone;
    }
}
