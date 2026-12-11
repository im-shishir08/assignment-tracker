
package com.lifesync.model;

public class FocusSession {

    private int id;
    private String taskTitle;
    private String startedAt;
    private String endedAt;
    private int durationMinutes;
    private boolean completed;

    public FocusSession(
            int id,
            String taskTitle,
            String startedAt,
            String endedAt,
            int durationMinutes,
            boolean completed) {

        this.id = id;
        this.taskTitle = taskTitle;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.durationMinutes = durationMinutes;
        this.completed = completed;
    }

    public int getId() {
        return id;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public String getStartedAt() {
        return startedAt;
    }

    public String getEndedAt() {
        return endedAt;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public boolean isCompleted() {
        return completed;
    }
}
