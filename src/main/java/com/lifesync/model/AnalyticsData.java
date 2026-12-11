
package com.lifesync.model;

import java.util.ArrayList;
import java.util.List;

public class AnalyticsData {

    private int totalTasks;
    private int completedTasks;
    private int pendingTasks;
    private int inProgressTasks;
    private int cancelledTasks;

    private double completionRate;

    private int totalFocusSessions;
    private int completedFocusSessions;
    private int totalFocusMinutes;

    private int activeHabits;
    private int habitCompletions;

    private int missedReminders;

    private List<DailyStat> dailyStats = new ArrayList<>();

    public int getTotalTasks() {
        return totalTasks;
    }

    public void setTotalTasks(int totalTasks) {
        this.totalTasks = totalTasks;
    }

    public int getCompletedTasks() {
        return completedTasks;
    }

    public void setCompletedTasks(int completedTasks) {
        this.completedTasks = completedTasks;
    }

    public int getPendingTasks() {
        return pendingTasks;
    }

    public void setPendingTasks(int pendingTasks) {
        this.pendingTasks = pendingTasks;
    }

    public int getInProgressTasks() {
        return inProgressTasks;
    }

    public void setInProgressTasks(int inProgressTasks) {
        this.inProgressTasks = inProgressTasks;
    }

    public int getCancelledTasks() {
        return cancelledTasks;
    }

    public void setCancelledTasks(int cancelledTasks) {
        this.cancelledTasks = cancelledTasks;
    }

    public double getCompletionRate() {
        return completionRate;
    }

    public void setCompletionRate(double completionRate) {
        this.completionRate = completionRate;
    }

    public int getTotalFocusSessions() {
        return totalFocusSessions;
    }

    public void setTotalFocusSessions(int totalFocusSessions) {
        this.totalFocusSessions = totalFocusSessions;
    }

    public int getCompletedFocusSessions() {
        return completedFocusSessions;
    }

    public void setCompletedFocusSessions(int completedFocusSessions) {
        this.completedFocusSessions = completedFocusSessions;
    }

    public int getTotalFocusMinutes() {
        return totalFocusMinutes;
    }

    public void setTotalFocusMinutes(int totalFocusMinutes) {
        this.totalFocusMinutes = totalFocusMinutes;
    }

    public int getActiveHabits() {
        return activeHabits;
    }

    public void setActiveHabits(int activeHabits) {
        this.activeHabits = activeHabits;
    }

    public int getHabitCompletions() {
        return habitCompletions;
    }

    public void setHabitCompletions(int habitCompletions) {
        this.habitCompletions = habitCompletions;
    }

    public int getMissedReminders() {
        return missedReminders;
    }

    public void setMissedReminders(int missedReminders) {
        this.missedReminders = missedReminders;
    }

    public List<DailyStat> getDailyStats() {
        return dailyStats;
    }

    public void setDailyStats(List<DailyStat> dailyStats) {
        this.dailyStats = dailyStats;
    }

    public static class DailyStat {

        private String date;
        private int completedTasks;
        private int totalTasks;

        public DailyStat(String date, int completedTasks, int totalTasks) {
            this.date = date;
            this.completedTasks = completedTasks;
            this.totalTasks = totalTasks;
        }

        public String getDate() {
            return date;
        }

        public int getCompletedTasks() {
            return completedTasks;
        }

        public int getTotalTasks() {
            return totalTasks;
        }
    }
}
