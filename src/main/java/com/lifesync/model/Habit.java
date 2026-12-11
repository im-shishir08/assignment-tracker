
package com.lifesync.model;

public class Habit {

    public enum Frequency {
        DAILY,
        WEEKLY,
        MONTHLY
    }

    private int id;
    private String name;
    private String description;
    private Frequency frequency;
    private int targetCount;
    private boolean active;

    public Habit(String name, String description,
                 Frequency frequency, int targetCount) {

        this.name = name;
        this.description = description;
        this.frequency = frequency;
        this.targetCount = targetCount;
        this.active = true;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Frequency getFrequency() {
        return frequency;
    }

    public void setFrequency(Frequency frequency) {
        this.frequency = frequency;
    }

    public int getTargetCount() {
        return targetCount;
    }

    public void setTargetCount(int targetCount) {
        this.targetCount = targetCount;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
