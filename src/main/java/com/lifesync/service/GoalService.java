
package com.lifesync.service;

import java.sql.SQLException;
import java.util.List;

import com.lifesync.model.Goal;
import com.lifesync.model.Milestone;
import com.lifesync.repository.GoalRepository;

public class GoalService {

    private final GoalRepository repository = new GoalRepository();

    // ==================== GOALS ====================

    public void addGoal(Goal goal) throws SQLException {

        validateGoal(goal);
        repository.save(goal);
    }

    public List<Goal> getAllGoals() throws SQLException {

        return repository.findAll();
    }

    public Goal getGoalById(int id) throws SQLException {

        return repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Goal not found."));
    }

    public void updateGoal(Goal goal) throws SQLException {

        validateGoal(goal);
        repository.update(goal);
    }

    public void deleteGoal(int id) throws SQLException {

        repository.delete(id);
    }

    private void validateGoal(Goal goal) {

        if (goal == null) {
            throw new IllegalArgumentException("Goal cannot be empty.");
        }

        if (goal.getTitle() == null || goal.getTitle().isBlank()) {
            throw new IllegalArgumentException("Goal title is required.");
        }

        if (goal.getStartDate() == null) {
            throw new IllegalArgumentException("Start date is required.");
        }

        if (goal.getTargetDate() != null
                && goal.getTargetDate().isBefore(goal.getStartDate())) {
            throw new IllegalArgumentException(
                    "Target date cannot be before start date.");
        }
    }

    // ==================== MILESTONES ====================

    public void addMilestone(Milestone milestone) throws SQLException {

        if (milestone == null) {
            throw new IllegalArgumentException(
                    "Milestone cannot be empty.");
        }

        if (milestone.getTitle() == null
                || milestone.getTitle().isBlank()) {
            throw new IllegalArgumentException(
                    "Milestone title is required.");
        }

        repository.saveMilestone(milestone);
    }

    public List<Milestone> getMilestones(int goalId)
            throws SQLException {

        return repository.findMilestonesByGoalId(goalId);
    }

    public void updateMilestone(Milestone milestone)
            throws SQLException {

        if (milestone == null
                || milestone.getTitle() == null
                || milestone.getTitle().isBlank()) {
            throw new IllegalArgumentException(
                    "Valid milestone title is required.");
        }

        repository.updateMilestone(milestone);
    }

    public void completeMilestone(int milestoneId, boolean completed)
            throws SQLException {

        repository.toggleMilestoneCompletion(
                milestoneId, completed);
    }

    public void deleteMilestone(int milestoneId)
            throws SQLException {

        repository.deleteMilestone(milestoneId);
    }

    // ==================== PROGRESS ====================

    public int getGoalProgress(int goalId) throws SQLException {

        List<Milestone> milestones = getMilestones(goalId);

        if (milestones.isEmpty()) {
            return 0;
        }

        long completedCount = milestones.stream()
                .filter(Milestone::isCompleted)
                .count();

        return (int) ((completedCount * 100) / milestones.size());
    }
}
