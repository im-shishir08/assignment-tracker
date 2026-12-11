
package com.lifesync.service;

import java.sql.SQLException;

import com.lifesync.repository.SettingsRepository;

public class SettingsService {

    private final SettingsRepository repository;

    public SettingsService() {
        repository = new SettingsRepository();
    }

    public String getTheme() throws SQLException {
        return repository.getSetting("theme", "Light");
    }

    public void saveTheme(String theme) throws SQLException {
        repository.saveSetting("theme", theme);
    }

    public String getDisplayName() throws SQLException {
        return repository.getSetting("display_name", "");
    }

    public void saveDisplayName(String name) throws SQLException {
        repository.saveSetting("display_name", name);
    }

    public int getFocusDuration() throws SQLException {
        return Integer.parseInt(
            repository.getSetting("focus_duration", "25")
        );
    }

    public void saveFocusDuration(int minutes) throws SQLException {
        repository.saveSetting(
            "focus_duration",
            String.valueOf(minutes)
        );
    }

    public int getBreakDuration() throws SQLException {
        return Integer.parseInt(
            repository.getSetting("break_duration", "5")
        );
    }

    public void saveBreakDuration(int minutes) throws SQLException {
        repository.saveSetting(
            "break_duration",
            String.valueOf(minutes)
        );
    }

    public boolean isReminderNotificationEnabled()
            throws SQLException {

        return Boolean.parseBoolean(
            repository.getSetting("reminder_notifications", "true")
        );
    }

    public void saveReminderNotification(boolean enabled)
            throws SQLException {

        repository.saveSetting(
            "reminder_notifications",
            String.valueOf(enabled)
        );
    }

    public void deleteAllData() throws SQLException {
        repository.deleteAllData();
    }
}
