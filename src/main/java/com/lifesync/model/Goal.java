
package com.lifesync.model;

import java.time.LocalDate;

public class Goal {

    public enum Priority {
        LOW,
        MEDIUM,
        HIGH
    }

    public enum Status {
        ACTIVE,
        COMPLETED,
        CANCELLED
    }

    private int id;
    private String title;
    private String description;
    private String category;
    private Priority priority;
    private LocalDate startDate;
    private LocalDate targetDate;
    private Status status;

    public Goal(String title, String description,
                String category, Priority priority,
                LocalDate startDate, LocalDate targetDate) {

        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.startDate = startDate;
        this.targetDate = targetDate;
        this.status = Status.ACTIVE;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
