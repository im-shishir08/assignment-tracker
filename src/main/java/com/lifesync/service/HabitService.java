
package com.lifesync.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.lifesync.model.Habit;
import com.lifesync.repository.HabitRepository;
import com.lifesync.repository.HabitRepository.HabitLog;

public class HabitService {

    private final HabitRepository repository = new HabitRepository();

    // Add a new habit
    public int addHabit(Habit habit) throws SQLException {

        validateHabit(habit);

        return repository.save(habit);
    }

    // Update an existing habit
    public boolean updateHabit(Habit habit) throws SQLException {

        if (habit.getId() <= 0) {
            throw new IllegalArgumentException("Invalid habit ID.");
        }

        validateHabit(habit);

        return repository.update(habit);
    }

    // Delete a habit
    public boolean deleteHabit(int id) throws SQLException {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid habit ID.");
        }

        return repository.delete(id);
    }

    // Get all habits
    public List<Habit> getAllHabits() throws SQLException {
        return repository.findAll();
    }

    // Get active habits
    public List<Habit> getActiveHabits() throws SQLException {
        return repository.findActive();
    }

    // Get habit by ID
    public Optional<Habit> getHabitById(int id) throws SQLException {
        return repository.findById(id);
    }

    // Update daily completion
    public void updateDailyCompletion(
            int habitId,
            LocalDate date,
            int completedCount,
            String note) throws SQLException {

        if (habitId <= 0) {
            throw new IllegalArgumentException("Invalid habit ID.");
        }

        if (date == null) {
            throw new IllegalArgumentException("Date is required.");
        }

        if (completedCount < 0) {
            throw new IllegalArgumentException(
                    "Completion count cannot be negative."
            );
        }

        Habit habit = repository.findById(habitId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Habit not found.")
                );

        if (completedCount > habit.getTargetCount()) {
            throw new IllegalArgumentException(
                    "Completion count cannot exceed the target."
            );
        }

        repository.saveDailyLog(
                habitId,
                date,
                completedCount,
                note
        );
    }

    // Get today's completion count
    public int getTodayCompletionCount(int habitId) throws SQLException {

        return repository.getDailyCompletionCount(
                habitId,
                LocalDate.now()
        );
    }

    // Check whether today's target is completed
    public boolean isCompletedToday(int habitId) throws SQLException {

        Habit habit = repository.findById(habitId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Habit not found.")
                );

        int completed = getTodayCompletionCount(habitId);

        return completed >= habit.getTargetCount();
    }

    // Calculate current streak
    public int getCurrentStreak(int habitId) throws SQLException {

        Habit habit = repository.findById(habitId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Habit not found.")
                );

        List<LocalDate> completedDates = getQualifiedDates(habit);

        LocalDate today = LocalDate.now();

        if (completedDates.isEmpty()) {
            return 0;
        }

        int streak = 0;

        LocalDate expectedDate = today;

        if (!completedDates.contains(today)) {
            expectedDate = today.minusDays(1);
        }

        for (LocalDate date : completedDates) {

            if (date.equals(expectedDate)) {

                streak++;
                expectedDate = expectedDate.minusDays(1);

            } else if (date.isBefore(expectedDate)) {
                break;
            }
        }

        return streak;
    }

    // Calculate best streak
    public int getBestStreak(int habitId) throws SQLException {

        Habit habit = repository.findById(habitId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Habit not found.")
                );

        List<LocalDate> dates = getQualifiedDates(habit);

        if (dates.isEmpty()) {
            return 0;
        }

        dates.sort(LocalDate::compareTo);

        int bestStreak = 1;
        int currentStreak = 1;

        for (int i = 1; i < dates.size(); i++) {

            if (isConsecutivePeriod(
                    dates.get(i - 1),
                    dates.get(i),
                    habit.getFrequency())) {

                currentStreak++;

            } else {
                currentStreak = 1;
            }

            bestStreak = Math.max(bestStreak, currentStreak);
        }

        return bestStreak;
    }

    // Get qualified completion dates
    private List<LocalDate> getQualifiedDates(Habit habit)
            throws SQLException {

        List<HabitLog> logs = repository.getAllLogs(habit.getId());

        List<LocalDate> dates = new ArrayList<>();

        for (HabitLog log : logs) {

            if (log.getCompletedCount() >= habit.getTargetCount()) {
                dates.add(log.getLogDate());
            }
        }

        return dates;
    }

    // Check consecutive periods
    private boolean isConsecutivePeriod(
            LocalDate previous,
            LocalDate current,
            Habit.Frequency frequency) {

        return switch (frequency) {

            case DAILY ->
                    current.equals(previous.plusDays(1));

            case WEEKLY ->
                    current.isAfter(previous)
                    && !current.isAfter(previous.plusDays(7))
                    && previous.getDayOfWeek() == current.getDayOfWeek();

            case MONTHLY ->
                    current.isAfter(previous)
                    && current.getDayOfMonth() == previous.getDayOfMonth()
                    && current.getYear() * 12 + current.getMonthValue()
                    == previous.getYear() * 12 + previous.getMonthValue() + 1;
        };
    }

    // Calculate today's progress percentage
    public int getTodayProgress(int habitId) throws SQLException {

        Habit habit = repository.findById(habitId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Habit not found.")
                );

        int completed = getTodayCompletionCount(habitId);

        return Math.min(
                100,
                (completed * 100) / habit.getTargetCount()
        );
    }

    // Validate habit
    private void validateHabit(Habit habit) {

        if (habit == null) {
            throw new IllegalArgumentException("Habit cannot be empty.");
        }

        if (habit.getName() == null || habit.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Habit name is required.");
        }

        if (habit.getFrequency() == null) {
            throw new IllegalArgumentException("Frequency is required.");
        }

        if (habit.getTargetCount() <= 0) {
            throw new IllegalArgumentException(
                    "Target count must be greater than zero."
            );
        }
    }
}
