
package com.lifesync.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Milestone {

    private int id;
    private int goalId;
    private String title;
    private LocalDate deadline;
    private boolean completed;
    private LocalDateTime completedAt;
    private int sortOrder;

    public Milestone(int goalId, String title,
                     LocalDate deadline, int sortOrder) {

        this.goalId = goalId;
        this.title = title;
        this.deadline = deadline;
        this.sortOrder = sortOrder;
        this.completed = false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getGoalId() {
        return goalId;
    }

    public void setGoalId(int goalId) {
        this.goalId = goalId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }
}
