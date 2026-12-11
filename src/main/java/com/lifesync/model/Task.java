package com.lifesync.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Task {

    // Task priority
    public enum Priority {
        LOW,
        MEDIUM,
        HIGH
    }

    // Task status
    public enum Status {
        PENDING,
        IN_PROGRESS,
        COMPLETED,
        CANCELLED
    }

    // Private fields (Encapsulation)
    private int id;
    private String title;
    private String description;

    private LocalDate taskDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalDateTime deadline;

    private Priority priority;
    private String category;
    private Status status;
    private String notes;

    // Constructor for creating a new task
    public Task(String title, String description,
                LocalDate taskDate,
                LocalTime startTime, LocalTime endTime,
                LocalDateTime deadline,
                Priority priority, String category,
                Status status, String notes) {

        this.title = title;
        this.description = description;
        this.taskDate = taskDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.deadline = deadline;
        this.priority = priority;
        this.category = category;
        this.status = status;
        this.notes = notes;
    }

    // Constructor for loading an existing task from database
    public Task(int id, String title, String description,
                LocalDate taskDate,
                LocalTime startTime, LocalTime endTime,
                LocalDateTime deadline,
                Priority priority, String category,
                Status status, String notes) {

        this(title, description, taskDate,
             startTime, endTime, deadline,
             priority, category, status, notes);

        this.id = id;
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

    public LocalDate getTaskDate() {
        return taskDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public LocalDateTime getDeadline() {
        return deadline;
    }

    public Priority getPriority() {
        return priority;
    }

    public String getCategory() {
        return category;
    }

    public Status getStatus() {
        return status;
    }

    public String getNotes() {
        return notes;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setTaskDate(LocalDate taskDate) {
        this.taskDate = taskDate;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public void setDeadline(LocalDateTime deadline) {
        this.deadline = deadline;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
