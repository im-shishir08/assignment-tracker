
package com.lifesync.model;

import java.time.LocalDateTime;

public class Reminder {

    public enum Status {
        SCHEDULED,
        DELIVERED,
        ACKNOWLEDGED,
        MISSED,
        CANCELLED
    }

    private int id;
    private String title;
    private String description;
    private LocalDateTime remindAt;
    private Integer relatedTaskId;
    private int leadMinutes;
    private boolean enabled;
    private Status status;
    private LocalDateTime deliveredAt;
    private LocalDateTime acknowledgedAt;

    public Reminder(String title, String description,
                    LocalDateTime remindAt, Integer relatedTaskId,
                    int leadMinutes) {

        this.title = title;
        this.description = description;
        this.remindAt = remindAt;
        this.relatedTaskId = relatedTaskId;
        this.leadMinutes = leadMinutes;
        this.enabled = true;
        this.status = Status.SCHEDULED;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getRemindAt() { return remindAt; }
    public void setRemindAt(LocalDateTime remindAt) { this.remindAt = remindAt; }

    public Integer getRelatedTaskId() { return relatedTaskId; }
    public void setRelatedTaskId(Integer relatedTaskId) { this.relatedTaskId = relatedTaskId; }

    public int getLeadMinutes() { return leadMinutes; }
    public void setLeadMinutes(int leadMinutes) { this.leadMinutes = leadMinutes; }

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }

    public LocalDateTime getAcknowledgedAt() { return acknowledgedAt; }
    public void setAcknowledgedAt(LocalDateTime acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; }
}
