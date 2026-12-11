
package com.lifesync.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class RecurringTask {

    public enum RecurrenceType {
        DAILY,
        WEEKLY,
        MONTHLY
    }

    private int id;
    private String title;
    private String description;
    private RecurrenceType recurrenceType;
    private int intervalValue;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate nextOccurrence;
    private LocalTime startTime;
    private LocalTime endTime;
    private Task.Priority priority;
    private String category;
    private boolean active;

    public RecurringTask(
            String title,
            String description,
            RecurrenceType recurrenceType,
            int intervalValue,
            LocalDate startDate,
            LocalDate endDate,
            LocalTime startTime,
            LocalTime endTime,
            Task.Priority priority,
            String category) {

        this.title = title;
        this.description = description;
        this.recurrenceType = recurrenceType;
        this.intervalValue = intervalValue;
        this.startDate = startDate;
        this.endDate = endDate;
        this.nextOccurrence = startDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.priority = priority;
        this.category = category;
        this.active = true;
    }

    // Getters

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public RecurrenceType getRecurrenceType() {
        return recurrenceType;
    }

    public int getIntervalValue() {
        return intervalValue;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public LocalDate getNextOccurrence() {
        return nextOccurrence;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public Task.Priority getPriority() {
        return priority;
    }

    public String getCategory() {
        return category;
    }

    public boolean isActive() {
        return active;
    }

    // Setters

    public void setId(int id) {
        this.id = id;
    }

    public void setNextOccurrence(LocalDate nextOccurrence) {
        this.nextOccurrence = nextOccurrence;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
