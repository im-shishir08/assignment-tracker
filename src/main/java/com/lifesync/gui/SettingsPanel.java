
package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.service.SettingsService;

public class SettingsPanel extends JPanel {

    private final SettingsService service;
    private final Runnable onSettingsSaved;
    private final Runnable onThemeChanged;

    private JTextField nameField;
    private JSpinner focusSpinner;
    private JSpinner breakSpinner;
    private JCheckBox notificationCheckBox;

    private final Color backgroundColor =
        Theme.BG;

    private final Color panelColor =
        Theme.SURFACE;

    private final Color textColor =
        Theme.TEXT;

    private final Color accentColor =
        Theme.ACCENT;

    public SettingsPanel() {
        this(() -> {});
    }

    public SettingsPanel(Runnable onSettingsSaved) {
        this(onSettingsSaved, () -> {});
    }

    public SettingsPanel(Runnable onSettingsSaved, Runnable onThemeChanged) {

        this.onSettingsSaved = onSettingsSaved;
        this.onThemeChanged = onThemeChanged;
        this.service = new SettingsService();

        setLayout(new BorderLayout());
        setBackground(backgroundColor);

        JPanel mainPanel = new JPanel();

        mainPanel.setLayout(
            new BoxLayout(mainPanel, BoxLayout.Y_AXIS)
        );

        mainPanel.setBackground(backgroundColor);

        mainPanel.setBorder(
            BorderFactory.createEmptyBorder(
                25, 30, 25, 30
            )
        );

        JLabel heading = new JLabel("Settings");

        heading.setFont(
            Theme.font(Font.BOLD, 28)
        );

        heading.setForeground(textColor);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        mainPanel.add(heading);
        mainPanel.add(Box.createVerticalStrut(20));

        createAppearanceSection(mainPanel);
        createProfileSection(mainPanel);
        createFocusSection(mainPanel);
        createNotificationSection(mainPanel);
        createDataSection(mainPanel);
        createAboutSection(mainPanel);

        JButton saveButton =
            createButton("Save All Settings");

        saveButton.setAlignmentX(LEFT_ALIGNMENT);

        saveButton.addActionListener(
            e -> saveSettings()
        );

        mainPanel.add(saveButton);
        mainPanel.add(Box.createVerticalStrut(20));

        JScrollPane scrollPane =
            new JScrollPane(mainPanel);

        scrollPane.setBorder(null);

        scrollPane.getViewport().setBackground(
            backgroundColor
        );

        scrollPane.getVerticalScrollBar()
            .setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        loadSettings();
    }

    private JPanel createSection(String title) {

        JPanel section = new JPanel();

        section.setLayout(
            new BoxLayout(section, BoxLayout.Y_AXIS)
        );

        section.setBackground(panelColor);

        section.setBorder(
            BorderFactory.createCompoundBorder(
                RoundedBorder.of(
                    Theme.BORDER
                ),
                BorderFactory.createEmptyBorder(
                    18, 20, 18, 20
                )
            )
        );

        section.setAlignmentX(LEFT_ALIGNMENT);

        section.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 300)
        );

        JLabel heading = new JLabel(title);

        heading.setFont(
            Theme.font(Font.BOLD, 17)
        );

        heading.setForeground(accentColor);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        section.add(heading);
        section.add(Box.createVerticalStrut(15));

        return section;
    }

    private JLabel createLabel(String text) {

        JLabel label = new JLabel(text);

        label.setForeground(textColor);

        label.setFont(
            Theme.font(Font.PLAIN, 14)
        );

        label.setAlignmentX(LEFT_ALIGNMENT);

        return label;
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(accentColor);
        button.setForeground(Theme.ON_ACCENT);
        button.setFocusPainted(false);

        button.setFont(
            Theme.font(Font.BOLD, 13)
        );

        button.setBorder(
            BorderFactory.createEmptyBorder(
                9, 18, 9, 18
            )
        );

        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private void addSection(
            JPanel mainPanel,
            JPanel section) {

        section.setAlignmentX(LEFT_ALIGNMENT);

        mainPanel.add(section);
        mainPanel.add(Box.createVerticalStrut(15));
    }

    private void createAppearanceSection(
            JPanel mainPanel) {

        JPanel section = createSection("Appearance");

        JComboBox<String> themeBox = new JComboBox<>(
            new String[] {"Light", "Dark"}
        );

        themeBox.setSelectedItem(Theme.isDark() ? "Dark" : "Light");
        themeBox.setMaximumSize(new Dimension(200, 35));
        themeBox.setAlignmentX(LEFT_ALIGNMENT);

        themeBox.addActionListener(e -> {

            boolean wantDark = "Dark".equals(themeBox.getSelectedItem());

            if (wantDark == Theme.isDark()) {
                return;
            }

            try {
                service.saveTheme(wantDark ? "Dark" : "Light");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(
                    this,
                    "Theme could not be saved: " + ex.getMessage(),
                    "Settings",
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            SwingUtilities.invokeLater(onThemeChanged);
        });

        section.add(createLabel("Theme"));
        section.add(Box.createVerticalStrut(7));
        section.add(themeBox);

        addSection(mainPanel, section);
    }

    private void createProfileSection(
            JPanel mainPanel) {

        JPanel section = createSection("Profile");

        nameField = new JTextField();

        nameField.setPreferredSize(
            new Dimension(400, 35)
        );

        nameField.setMaximumSize(
            new Dimension(400, 35)
        );

        nameField.setAlignmentX(LEFT_ALIGNMENT);

        section.add(createLabel("Display Name"));
        section.add(Box.createVerticalStrut(7));
        section.add(nameField);

        addSection(mainPanel, section);
    }

    private void createFocusSection(
            JPanel mainPanel) {

        JPanel section = createSection(
            "Focus Preferences"
        );

        focusSpinner = new JSpinner(
            new SpinnerNumberModel(
                25, 1, 180, 5
            )
        );

        breakSpinner = new JSpinner(
            new SpinnerNumberModel(
                5, 1, 60, 1
            )
        );

        focusSpinner.setAlignmentX(LEFT_ALIGNMENT);
        breakSpinner.setAlignmentX(LEFT_ALIGNMENT);

        section.add(
            createLabel(
                "Default Focus Duration (minutes)"
            )
        );

        section.add(Box.createVerticalStrut(7));
        section.add(focusSpinner);

        section.add(Box.createVerticalStrut(15));

        section.add(
            createLabel(
                "Default Break Duration (minutes)"
            )
        );

        section.add(Box.createVerticalStrut(7));
        section.add(breakSpinner);

        addSection(mainPanel, section);
    }

    private void createNotificationSection(
            JPanel mainPanel) {

        JPanel section = createSection(
            "Notifications"
        );

        notificationCheckBox = new JCheckBox(
            "Enable reminder notifications"
        );

        notificationCheckBox.setBackground(panelColor);
        notificationCheckBox.setForeground(textColor);
        notificationCheckBox.setFocusPainted(false);
        notificationCheckBox.setAlignmentX(LEFT_ALIGNMENT);

        section.add(notificationCheckBox);

        addSection(mainPanel, section);
    }

    private void deleteAllData() {

        Object[] options = {"Delete Everything", "Cancel"};

        int choice = JOptionPane.showOptionDialog(
            this,
            "Are you sure you want to delete ALL your data?\n\n"
                + "This will permanently remove every assignment, task, reminder,\n"
                + "event, goal, habit, note, list, expense and focus session,\n"
                + "along with your profile settings.\n\n"
                + "This cannot be undone. Make a backup first if you might need it.",
            "Delete All Data",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null,
            options,
            options[1]
        );

        if (choice != 0) {
            return;
        }

        try {
            service.deleteAllData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Data could not be deleted: " + ex.getMessage(),
                "Delete All Data",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        JOptionPane.showMessageDialog(
            this,
            "All data has been deleted.",
            "Delete All Data",
            JOptionPane.INFORMATION_MESSAGE
        );

        // Rebuild the window so every page shows the now-empty data.
        SwingUtilities.invokeLater(onThemeChanged);
    }

    private void createDataSection(
            JPanel mainPanel) {

        JPanel section = createSection(
            "Data Management"
        );

        section.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 480)
        );

        section.add(
            createLabel(
                "Create a copy of your LifeSync database."
            )
        );

        section.add(Box.createVerticalStrut(12));

        JButton backupButton =
            createButton("Backup Database");

        backupButton.setAlignmentX(LEFT_ALIGNMENT);

        backupButton.addActionListener(
            e -> backupDatabase()
        );

        section.add(backupButton);

        section.add(Box.createVerticalStrut(15));

        section.add(
            createLabel(
                "Restore your data from an existing backup."
            )
        );

        section.add(Box.createVerticalStrut(12));

        JButton restoreButton =
            createButton("Restore Database");

        restoreButton.setAlignmentX(LEFT_ALIGNMENT);

        restoreButton.addActionListener(
            e -> restoreDatabase()
        );

        section.add(restoreButton);

        // ---- Danger zone ----
        section.add(Box.createVerticalStrut(22));

        JLabel dangerLabel = createLabel(
            "Permanently delete all your data. This cannot be undone."
        );
        dangerLabel.setForeground(Theme.DANGER);
        section.add(dangerLabel);
        section.add(Box.createVerticalStrut(12));

        JButton deleteAllButton =
            createButton("Delete All Data");
        deleteAllButton.setBackground(Theme.DANGER);
        deleteAllButton.setForeground(Theme.ON_ACCENT);
        deleteAllButton.setAlignmentX(LEFT_ALIGNMENT);
        deleteAllButton.addActionListener(
            e -> deleteAllData()
        );
        section.add(deleteAllButton);

        addSection(mainPanel, section);
    }

    private void createAboutSection(
            JPanel mainPanel) {

        JPanel section = createSection(
            "About Assignment Tracker"
        );

        JLabel info = new JLabel(
            "<html>" +
            "<b>Assignment Tracker</b><br><br>" +
            "Personal Assignment Management Application<br>" +
            "Built with Java Swing and SQLite<br>" +
            "</html>"
        );

        info.setForeground(textColor);

        info.setFont(
            Theme.font(Font.PLAIN, 14)
        );

        info.setAlignmentX(LEFT_ALIGNMENT);

        section.add(info);

        addSection(mainPanel, section);
    }

    private void loadSettings() {

        try {

            nameField.setText(
                service.getDisplayName()
            );

            focusSpinner.setValue(
                service.getFocusDuration()
            );

            breakSpinner.setValue(
                service.getBreakDuration()
            );

            notificationCheckBox.setSelected(
                service.isReminderNotificationEnabled()
            );

        } catch (SQLException | NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Could not load settings:\n"
                    + e.getMessage(),
                "Settings Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public void saveSettings() {

        try {

            String displayName =
                nameField.getText().trim();

            int focusDuration =
                (Integer) focusSpinner.getValue();

            int breakDuration =
                (Integer) breakSpinner.getValue();

            boolean notificationsEnabled =
                notificationCheckBox.isSelected();

            service.saveDisplayName(displayName);

            service.saveFocusDuration(
                focusDuration
            );

            service.saveBreakDuration(
                breakDuration
            );

            service.saveReminderNotification(
                notificationsEnabled
            );

            onSettingsSaved.run();

            JOptionPane.showMessageDialog(
                this,
                "Settings saved successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Could not save settings:\n"
                    + e.getMessage(),
                "Save Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // -----------------------------------------
    // BACKUP DATABASE
    // -----------------------------------------

    private void backupDatabase() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle(
            "Save LifeSync Database Backup"
        );

        chooser.setSelectedFile(
            new File("lifesync-backup.db")
        );

        chooser.setFileFilter(
            new FileNameExtensionFilter(
                "SQLite Database (*.db)",
                "db"
            )
        );

        int result = chooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = chooser.getSelectedFile();

        if (!selectedFile.getName()
                .toLowerCase(java.util.Locale.ROOT)
                .endsWith(".db")) {

            selectedFile = new File(
                selectedFile.getAbsolutePath() + ".db"
            );
        }

        try {

            File originalDatabase =
                new File("data/lifesync.db").getCanonicalFile();

            File backupFile =
                selectedFile.getCanonicalFile();

            if (backupFile.equals(originalDatabase)) {

                JOptionPane.showMessageDialog(
                    this,
                    "You cannot overwrite the original database!",
                    "Invalid Backup Location",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            if (backupFile.exists()) {

                int overwrite = JOptionPane.showConfirmDialog(
                    this,
                    "This file already exists. Replace it?",
                    "Confirm Backup",
                    JOptionPane.YES_NO_OPTION
                );

                if (overwrite != JOptionPane.YES_OPTION) {
                    return;
                }

                Files.delete(backupFile.toPath());
            }

            File parent = backupFile.getParentFile();

            if (parent == null ||
                    !parent.exists() ||
                    !parent.isDirectory()) {

                JOptionPane.showMessageDialog(
                    this,
                    "The selected folder does not exist.",
                    "Backup Error",
                    JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            vacuumDatabaseTo(backupFile.toPath());

            JOptionPane.showMessageDialog(
                this,
                "Database backup created successfully!\n\n"
                    + backupFile.getAbsolutePath(),
                "Backup Complete",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Backup failed:\n" + e.getMessage(),
                "Backup Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // -----------------------------------------
    // RESTORE DATABASE
    // -----------------------------------------

    private void restoreDatabase() {

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle(
            "Select LifeSync Database Backup"
        );

        chooser.setFileFilter(
            new FileNameExtensionFilter(
                "SQLite Database (*.db)",
                "db"
            )
        );

        int result = chooser.showOpenDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = chooser.getSelectedFile();

        try {

            File originalDatabase =
                new File("data/lifesync.db").getCanonicalFile();

            File backupFile =
                selectedFile.getCanonicalFile();

            if (!backupFile.exists() || !backupFile.isFile()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Selected backup file does not exist.",
                    "Restore Error",
                    JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            if (backupFile.equals(originalDatabase)) {

                JOptionPane.showMessageDialog(
                    this,
                    "You cannot restore the original database file.",
                    "Invalid Backup",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            // Validate selected backup before doing anything.
            if (!isValidDatabase(backupFile.toPath())) {

                JOptionPane.showMessageDialog(
                    this,
                    "This is not a valid LifeSync database backup.\n"
                        + "The database may be corrupted or incompatible.",
                    "Invalid Backup",
                    JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            int confirmation = JOptionPane.showConfirmDialog(
                this,
                "WARNING!\n\n"
                    + "Restoring this backup will replace your current "
                    + "LifeSync data.\n\n"
                    + "A safety backup of your current database "
                    + "will be created automatically.\n\n"
                    + "Do you want to continue?",
                "Confirm Database Restore",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
            );

            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            Path databaseDirectory =
                originalDatabase.toPath().getParent();

            Files.createDirectories(databaseDirectory);

            // Create a temporary file for the restored database.
            Path restoreTemp = Files.createTempFile(
                databaseDirectory,
                "lifesync-restore-",
                ".db"
            );

            Path safetyBackup = null;

            try {

                // Copy selected backup to a temporary file.
                Files.copy(
                    backupFile.toPath(),
                    restoreTemp,
                    StandardCopyOption.REPLACE_EXISTING
                );

                // Validate copied database too.
                if (!isValidDatabase(restoreTemp)) {
                    throw new SQLException(
                        "The selected backup could not be validated."
                    );
                }

                // Create safety backup of the current database.
                if (Files.exists(originalDatabase.toPath())) {

                    safetyBackup = createSafetyBackup(
                        databaseDirectory
                    );
                }

                // Replace original database with restored database.
                try {

                    Files.move(
                        restoreTemp,
                        originalDatabase.toPath(),
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                    );

                } catch (java.nio.file.AtomicMoveNotSupportedException e) {

                    Files.move(
                        restoreTemp,
                        originalDatabase.toPath(),
                        StandardCopyOption.REPLACE_EXISTING
                    );
                }

            } finally {

                Files.deleteIfExists(restoreTemp);
            }

            String message =
                "Database restored successfully!\n\n"
                + "Please close and restart LifeSync "
                + "to load the restored data.";

            if (safetyBackup != null) {

                message += "\n\nYour previous database was saved at:\n"
                    + safetyBackup.toAbsolutePath();
            }

            JOptionPane.showMessageDialog(
                this,
                message,
                "Restore Complete",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Database restore failed:\n\n"
                    + e.getMessage()
                    + "\n\nYour original database has not been "
                    + "intentionally deleted.",
                "Restore Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // -----------------------------------------
    // DATABASE VALIDATION
    // -----------------------------------------

    private boolean isValidDatabase(Path databasePath) {

        String url = "jdbc:sqlite:" + databasePath.toAbsolutePath();

        try (
            Connection connection =
                DriverManager.getConnection(url);

            Statement statement =
                connection.createStatement()
        ) {

            // Check database integrity.
            try (
                ResultSet result =
                    statement.executeQuery("PRAGMA integrity_check")
            ) {

                if (!result.next() ||
                        !"ok".equalsIgnoreCase(result.getString(1))) {

                    return false;
                }
            }

            // Make sure this database contains the LifeSync settings table.
            try (
                ResultSet result = statement.executeQuery(
                    "SELECT name FROM sqlite_master "
                    + "WHERE type='table' AND name='settings'"
                )
            ) {

                return result.next();
            }

        } catch (SQLException e) {

            return false;
        }
    }

    // -----------------------------------------
    // CREATE SAFETY BACKUP
    // -----------------------------------------

    private Path createSafetyBackup(Path directory)
            throws Exception {

        Path safetyBackup = Files.createTempFile(
            directory,
            "lifesync-safety-",
            ".db"
        );

        // VACUUM INTO requires the destination not to exist.
        Files.deleteIfExists(safetyBackup);

        try {

            vacuumDatabaseTo(safetyBackup);

            return safetyBackup;

        } catch (Exception e) {

            Files.deleteIfExists(safetyBackup);
            throw e;
        }
    }

    // -----------------------------------------
    // SQLITE VACUUM BACKUP
    // -----------------------------------------

    private void vacuumDatabaseTo(Path destination)
            throws SQLException {

        String path = destination.toAbsolutePath()
            .toString()
            .replace("'", "''");

        try (
            Connection connection =
                DatabaseConnection.getConnection();

            Statement statement =
                connection.createStatement()
        ) {

            statement.execute(
                "VACUUM INTO '" + path + "'"
            );
        }
    }

    // -----------------------------------------
    // REFRESH SETTINGS
    // -----------------------------------------

    public void refreshData() {
        loadSettings();
    }
}
