
package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

import com.lifesync.model.Reminder;
import com.lifesync.repository.ReminderRepository;
import com.lifesync.service.ReminderService;

public class ReminderPanel extends JPanel {

    private final ReminderRepository repository = new ReminderRepository();
    private final ReminderService service = new ReminderService();

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JLabel totalLabel = new JLabel("Total: 0");
    private final JLabel upcomingLabel = new JLabel("Upcoming: 0");

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Timer notificationTimer;

    public ReminderPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel heading = new JLabel("Reminders");
        heading.setFont(Theme.font(Font.BOLD, 27));
        heading.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel("Manage your important reminders and notifications");
        subtitle.setForeground(Theme.MUTED);

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);
        header.add(heading);
        header.add(Box.createVerticalStrut(7));
        header.add(subtitle);

        add(header, BorderLayout.NORTH);

        String[] columns = {
                "ID", "Title", "Date & Time", "Lead (min)",
                "Related Task", "Status", "Enabled"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new HoverTable(tableModel);
        table.setRowHeight(34);
        table.setBackground(Theme.SURFACE);
        table.setForeground(Theme.TEXT);
        table.setGridColor(Theme.BORDER);
        table.setSelectionBackground(Theme.SELECTION);
        table.setSelectionForeground(Theme.TEXT);

        table.getTableHeader().setBackground(Theme.SURFACE_ALT);
        table.getTableHeader().setForeground(Theme.TEXT);
        table.getTableHeader().setFont(Theme.font(Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Theme.SURFACE);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setOpaque(false);
        center.add(scrollPane, BorderLayout.CENTER);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        stats.setOpaque(false);

        totalLabel.setForeground(Theme.ACCENT);
        upcomingLabel.setForeground(Theme.INFO);

        stats.add(totalLabel);
        stats.add(upcomingLabel);

        center.add(stats, BorderLayout.SOUTH);

        add(center, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        buttons.setOpaque(false);

        JButton addButton = createButton("Add Reminder");
        JButton editButton = createButton("Edit");
        JButton deleteButton = createButton("Delete");
        JButton toggleButton = createButton("Enable / Disable");
        JButton acknowledgeButton = createButton("Acknowledge");
        JButton refreshButton = createButton("Refresh");

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(toggleButton);
        buttons.add(acknowledgeButton);
        buttons.add(refreshButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(buttons, BorderLayout.CENTER);

        add(bottom, BorderLayout.SOUTH);

        addButton.addActionListener(e -> addReminder());
        editButton.addActionListener(e -> editReminder());
        deleteButton.addActionListener(e -> deleteReminder());
        toggleButton.addActionListener(e -> toggleReminder());
        acknowledgeButton.addActionListener(e -> acknowledgeReminder());
        refreshButton.addActionListener(e -> refreshReminders());

        refreshReminders();

        notificationTimer = new Timer(5000, e -> checkNotifications());
        notificationTimer.start();
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setBackground(Theme.SURFACE_ALT);
        button.setForeground(Theme.TEXT);
        button.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        return button;
    }

    public void refreshReminders() {

        try {
            List<Reminder> reminders = repository.findAll();

            tableModel.setRowCount(0);

            int upcoming = 0;

            for (Reminder reminder : reminders) {

                if (reminder.getStatus() == Reminder.Status.SCHEDULED) {
                    upcoming++;
                }

                tableModel.addRow(new Object[]{
                        reminder.getId(),
                        reminder.getTitle(),
                        reminder.getRemindAt().format(formatter),
                        reminder.getLeadMinutes(),
                        reminder.getRelatedTaskId() == null
                                ? "-"
                                : reminder.getRelatedTaskId(),
                        reminder.getStatus(),
                        reminder.isEnabled() ? "Yes" : "No"
                });
            }

            totalLabel.setText("Total: " + reminders.size());
            upcomingLabel.setText("Upcoming: " + upcoming);

        } catch (Exception e) {
            showError(e);
        }
    }

    private void checkNotifications() {

        try {

            // Then retrieve reminders ready for notification.
            List<Reminder> dueReminders = service.getDueReminders();

            
            // First identify missed reminders.
            service.markMissedReminders();



            refreshReminders();

            for (Reminder reminder : dueReminders) {

                JOptionPane.showMessageDialog(
                        this,
                        reminder.getDescription() == null
                                || reminder.getDescription().isBlank()
                                ? reminder.getTitle()
                                : reminder.getTitle() + "\n\n"
                                    + reminder.getDescription(),
                        "LifeSync Reminder",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (Exception e) {
            showError(e);
        }
    }

    private void addReminder() {

        Reminder reminder = showReminderDialog(null);

        if (reminder == null) {
            return;
        }

        try {
            repository.save(reminder);
            refreshReminders();

            JOptionPane.showMessageDialog(this, "Reminder added successfully!");

        } catch (Exception e) {
            showError(e);
        }
    }

    private void editReminder() {

        Reminder selected = getSelectedReminder();

        if (selected == null) {
            return;
        }

        if (selected.getStatus() != Reminder.Status.SCHEDULED) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only scheduled reminders can be edited."
            );
            return;
        }

        Reminder updated = showReminderDialog(selected);

        if (updated == null) {
            return;
        }

        try {
            updated.setId(selected.getId());
            updated.setStatus(Reminder.Status.SCHEDULED);
            updated.setEnabled(true);

            repository.update(updated);
            refreshReminders();

        } catch (Exception e) {
            showError(e);
        }
    }

    private void deleteReminder() {

        Reminder selected = getSelectedReminder();

        if (selected == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete this reminder?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            repository.delete(selected.getId());
            refreshReminders();

        } catch (Exception e) {
            showError(e);
        }
    }

    private void toggleReminder() {

        Reminder selected = getSelectedReminder();

        if (selected == null) {
            return;
        }

        try {
            boolean result = service.setEnabled(
                    selected.getId(),
                    !selected.isEnabled()
            );

            if (!result) {
                JOptionPane.showMessageDialog(
                        this,
                        "This reminder cannot be enabled or disabled."
                );
            }

            refreshReminders();

        } catch (Exception e) {
            showError(e);
        }
    }

    private void acknowledgeReminder() {

        Reminder selected = getSelectedReminder();

        if (selected == null) {
            return;
        }

        try {
            boolean result = service.acknowledgeReminder(selected.getId());

            if (!result) {
                JOptionPane.showMessageDialog(
                        this,
                        "Only delivered reminders can be acknowledged."
                );
            }

            refreshReminders();

        } catch (Exception e) {
            showError(e);
        }
    }

    private Reminder getSelectedReminder() {

        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a reminder first."
            );
            return null;
        }

        int id = (int) tableModel.getValueAt(row, 0);

        try {
            return repository.findById(id).orElse(null);

        } catch (Exception e) {
            showError(e);
            return null;
        }
    }

    private Reminder showReminderDialog(Reminder existing) {

        JTextField titleField = new JTextField(
                existing == null ? "" : existing.getTitle()
        );

        JTextField descriptionField = new JTextField(
                existing == null ? "" : existing.getDescription()
        );

        DateTimePickerField dateTimeField = new DateTimePickerField(
                existing == null
                        ? LocalDateTime.now().plusHours(1).format(formatter)
                        : existing.getRemindAt().format(formatter)
        );

        JTextField leadField = new JTextField(
                existing == null
                        ? "0"
                        : String.valueOf(existing.getLeadMinutes())
        );

        JTextField relatedTaskField = new JTextField(
                existing == null || existing.getRelatedTaskId() == null
                        ? ""
                        : String.valueOf(existing.getRelatedTaskId())
        );

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

        form.add(new JLabel("Title:"));
        form.add(titleField);

        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        form.add(new JLabel("Date & Time:"));
        form.add(dateTimeField);

        form.add(new JLabel("Lead Minutes:"));
        form.add(leadField);

        form.add(new JLabel("Related Task ID (optional):"));
        form.add(relatedTaskField);

        while (true) {

            int result = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    existing == null ? "Add Reminder" : "Edit Reminder",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            try {
                String title = titleField.getText().trim();

                if (title.isEmpty()) {
                    throw new IllegalArgumentException("Title is required.");
                }

                LocalDateTime remindAt = LocalDateTime.parse(
                        dateTimeField.getText().trim(),
                        formatter
                );

                int leadMinutes = Integer.parseInt(
                        leadField.getText().trim()
                );

                if (leadMinutes < 0) {
                    throw new IllegalArgumentException(
                            "Lead minutes cannot be negative."
                    );
                }

                Integer relatedTaskId = null;

                if (!relatedTaskField.getText().trim().isEmpty()) {
                    relatedTaskId = Integer.parseInt(
                            relatedTaskField.getText().trim()
                    );

                    if (relatedTaskId <= 0) {
                        throw new IllegalArgumentException(
                                "Related Task ID must be positive."
                        );
                    }
                }

                return new Reminder(
                        title,
                        descriptionField.getText().trim(),
                        remindAt,
                        relatedTaskId,
                        leadMinutes
                );

            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        this,
                        "Invalid input: " + e.getMessage(),
                        "Validation Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void showError(Exception e) {
        JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Reminder Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    /** Stops background timers when the window is rebuilt (e.g. theme change). */
    public void stopTimers() {
        if (notificationTimer != null) {
            notificationTimer.stop();
        }
    }
}
