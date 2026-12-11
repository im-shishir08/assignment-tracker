
package com.lifesync.service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.lifesync.model.Reminder;
import com.lifesync.repository.ReminderRepository;

public class ReminderService {

    private final ReminderRepository repository = new ReminderRepository();

    // Finds reminders that are ready for notification
    public List<Reminder> getDueReminders() throws SQLException {

    List<Reminder> dueReminders = new ArrayList<>();
    List<Reminder> allReminders = repository.findAll();

    LocalDateTime now = LocalDateTime.now();

    for (Reminder reminder : allReminders) {

        if (!reminder.isEnabled()) {
            continue;
        }

        if (reminder.getStatus() != Reminder.Status.SCHEDULED) {
            continue;
        }

        // Allow a 1-minute grace period after reminder time.
        if (now.isAfter(reminder.getRemindAt().plusMinutes(1))) {
          continue;
        }

        LocalDateTime notificationTime =
                reminder.getRemindAt().minusMinutes(
                        reminder.getLeadMinutes()
                );

        if (!now.isBefore(notificationTime)) {

            reminder.setStatus(Reminder.Status.DELIVERED);
            reminder.setDeliveredAt(now);

            repository.update(reminder);

            dueReminders.add(reminder);
        }
    }

    return dueReminders;
}

    // Marks overdue reminders as missed
    // Marks overdue reminders as missed
public int markMissedReminders() throws SQLException {

    List<Reminder> allReminders = repository.findAll();

    LocalDateTime now = LocalDateTime.now();
    int missedCount = 0;

    for (Reminder reminder : allReminders) {

        if (!reminder.isEnabled()) {
            continue;
        }

        if (reminder.getStatus() != Reminder.Status.SCHEDULED
                && reminder.getStatus() != Reminder.Status.DELIVERED) {
            continue;
        }

        if (now.isAfter(reminder.getRemindAt().plusMinutes(1))) {

            reminder.setStatus(Reminder.Status.MISSED);
            reminder.setEnabled(false);

            repository.update(reminder);
            missedCount++;
        }
    }

    return missedCount;
}

    // Acknowledges a delivered reminder
    public boolean acknowledgeReminder(int id) throws SQLException {

        var optionalReminder = repository.findById(id);

        if (optionalReminder.isEmpty()) {
            return false;
        }

        Reminder reminder = optionalReminder.get();

        if (reminder.getStatus() != Reminder.Status.DELIVERED) {
            return false;
        }

        reminder.setStatus(Reminder.Status.ACKNOWLEDGED);
        reminder.setAcknowledgedAt(LocalDateTime.now());
        reminder.setEnabled(false);

        return repository.update(reminder);
    }

    // Enables or disables a reminder
    public boolean setEnabled(int id, boolean enabled) throws SQLException {

        var optionalReminder = repository.findById(id);

        if (optionalReminder.isEmpty()) {
            return false;
        }

        Reminder reminder = optionalReminder.get();

        if (reminder.getStatus() == Reminder.Status.ACKNOWLEDGED
                || reminder.getStatus() == Reminder.Status.CANCELLED
                || reminder.getStatus() == Reminder.Status.MISSED) {
            return false;
        }

        reminder.setEnabled(enabled);

        return repository.update(reminder);
    }

    // Cancels a reminder
    public boolean cancelReminder(int id) throws SQLException {

        var optionalReminder = repository.findById(id);

        if (optionalReminder.isEmpty()) {
            return false;
        }

        Reminder reminder = optionalReminder.get();

        reminder.setStatus(Reminder.Status.CANCELLED);
        reminder.setEnabled(false);

        return repository.update(reminder);
    }
    public List<Reminder> getAllRemindersForDashboard()
        throws SQLException {
    return repository.findAll();
}
}
