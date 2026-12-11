package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.lifesync.model.RecurringTask;
import com.lifesync.model.Task;
import com.lifesync.repository.RecurringTaskRepository;
import com.lifesync.service.RecurringTaskService;

public class RecurringTaskPanel extends JPanel {

    private final RecurringTaskRepository repository =
            new RecurringTaskRepository();

    private final RecurringTaskService service =
            new RecurringTaskService();

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JLabel totalLabel = new JLabel("Total: 0");
    private final JLabel activeLabel = new JLabel("Active: 0");

    private final Color background = Theme.BG;
    private final Color panelColor = Theme.SURFACE;
    private final Color textColor = Theme.TEXT;
    private final Color mutedColor = Theme.MUTED;
    private final Color accentColor = Theme.ACCENT;

    public RecurringTaskPanel() {

        setLayout(new BorderLayout(0, 18));
        setBackground(background);
        setBorder(new EmptyBorder(25, 28, 25, 28));

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Recurring Tasks");
        title.setFont(Theme.font(Font.BOLD, 28));
        title.setForeground(textColor);

        JLabel subtitle = new JLabel(
                "Manage tasks that repeat automatically.");
        subtitle.setForeground(mutedColor);
        subtitle.setFont(Theme.font(Font.PLAIN, 13));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.add(title);
        heading.add(Box.createVerticalStrut(7));
        heading.add(subtitle);

        header.add(heading, BorderLayout.WEST);

        // Statistics
        JPanel statistics = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        statistics.setOpaque(false);

        styleStatLabel(totalLabel);
        styleStatLabel(activeLabel);

        statistics.add(totalLabel);
        statistics.add(activeLabel);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(statistics, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);

        // Table
        String[] columns = {
                "ID", "Title", "Repeat", "Interval",
                "Start Date", "End Date", "Time",
                "Priority", "Category", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new HoverTable(tableModel);
        table.setRowHeight(38);
        table.setFont(Theme.font(Font.PLAIN, 12));
        table.setForeground(textColor);
        table.setBackground(panelColor);
        table.setGridColor(Theme.BORDER);
        table.setSelectionBackground(Theme.SELECTION);
        table.setSelectionForeground(Theme.TEXT);
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getTableHeader().setBackground(Theme.SURFACE_ALT);
        table.getTableHeader().setForeground(textColor);
        table.getTableHeader().setFont(
                Theme.font(Font.BOLD, 12));
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));

        table.getColumnModel().getColumn(0).setPreferredWidth(35);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(60);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(RoundedBorder.of(
                Theme.BORDER));
        scrollPane.getViewport().setBackground(panelColor);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        buttons.setOpaque(false);

        JButton addButton = createButton("Add Recurring Task", accentColor);
        JButton editButton = createButton("Edit", Theme.ACCENT);
        JButton deleteButton = createButton("Delete", Theme.DANGER);
        JButton toggleButton = createButton("Pause / Resume",
                Theme.PURPLE);
        JButton refreshButton = createButton("Refresh",
                Theme.NEUTRAL);

        addButton.addActionListener(e -> addTask());
        editButton.addActionListener(e -> editTask());
        deleteButton.addActionListener(e -> deleteTask());
        toggleButton.addActionListener(e -> toggleTask());
        refreshButton.addActionListener(e -> refreshTasks());

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(toggleButton);
        buttons.add(refreshButton);

        add(buttons, BorderLayout.SOUTH);

        refreshTasks();
    }

    private void styleStatLabel(JLabel label) {
        label.setForeground(accentColor);
        label.setFont(Theme.font(Font.BOLD, 13));
        label.setBorder(new EmptyBorder(8, 12, 8, 12));
        label.setOpaque(true);
        label.setBackground(panelColor);
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setForeground(Theme.ON_ACCENT);
        button.setBackground(color);
        button.setFont(Theme.font(Font.BOLD, 12));
        button.setBorder(new EmptyBorder(10, 15, 10, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // Refresh table and generate due tasks
    public void refreshTasks() {

        try {
            service.generateDueTasks();

            List<RecurringTask> tasks = repository.findAll();

            tableModel.setRowCount(0);

            int activeCount = 0;

            for (RecurringTask task : tasks) {

                if (task.isActive()) {
                    activeCount++;
                }

                String time = formatTime(task);

                tableModel.addRow(new Object[]{
                        task.getId(),
                        task.getTitle(),
                        task.getRecurrenceType(),
                        task.getIntervalValue(),
                        task.getStartDate(),
                        task.getEndDate() == null
                                ? "No end date" : task.getEndDate(),
                        time,
                        task.getPriority(),
                        task.getCategory(),
                        task.isActive() ? "Active" : "Paused"
                });
            }

            totalLabel.setText("Total: " + tasks.size());
            activeLabel.setText("Active: " + activeCount);

        } catch (SQLException e) {
            showError("Could not load recurring tasks.", e);
        }
    }

    private String formatTime(RecurringTask task) {

        if (task.getStartTime() == null) {
            return "Anytime";
        }

        if (task.getEndTime() == null) {
            return task.getStartTime().toString();
        }

        return task.getStartTime() + " - " + task.getEndTime();
    }

    // Add recurring task
    private void addTask() {

        RecurringTask task = showTaskDialog(null);

        if (task == null) {
            return;
        }

        try {
            repository.save(task);
            refreshTasks();

            JOptionPane.showMessageDialog(
                    this, "Recurring task added successfully!");

        } catch (SQLException e) {
            showError("Could not save recurring task.", e);
        }
    }

    // Edit recurring task
    private void editTask() {

        RecurringTask existing = getSelectedTask();

        if (existing == null) {
            return;
        }

        RecurringTask updated = showTaskDialog(existing);

        if (updated == null) {
            return;
        }

        updated.setId(existing.getId());
        updated.setNextOccurrence(existing.getNextOccurrence());
        updated.setActive(existing.isActive());

        try {
            repository.update(updated);
            refreshTasks();

            JOptionPane.showMessageDialog(
                    this, "Recurring task updated successfully!");

        } catch (SQLException e) {
            showError("Could not update recurring task.", e);
        }
    }

    // Delete recurring task
    private void deleteTask() {

        RecurringTask task = getSelectedTask();

        if (task == null) {
            return;
        }

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Deleting this recurring task will also delete its "
                        + "generated tasks and occurrence history.\n\n"
                        + "Are you sure?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.delete(task.getId());
            refreshTasks();

            JOptionPane.showMessageDialog(
                    this, "Recurring task deleted successfully!");

        } catch (SQLException e) {
            showError("Could not delete recurring task.", e);
        }
    }

    // Pause or resume recurring task
    private void toggleTask() {

        RecurringTask task = getSelectedTask();

        if (task == null) {
            return;
        }

        try {
            service.setActive(task.getId(), !task.isActive());
            refreshTasks();

        } catch (SQLException e) {
            showError("Could not change task status.", e);
        }
    }

    // Get selected recurring task
    private RecurringTask getSelectedTask() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this, "Please select a recurring task first.");
            return null;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);

        try {
            return repository.findById(id).orElse(null);

        } catch (SQLException e) {
            showError("Could not find recurring task.", e);
            return null;
        }
    }

    // Task creation and editing dialog
    private RecurringTask showTaskDialog(RecurringTask existing) {

        JTextField titleField = new JTextField(
                existing == null ? "" : existing.getTitle());

        JTextField descriptionField = new JTextField(
                existing == null || existing.getDescription() == null
                        ? "" : existing.getDescription());

        JComboBox<RecurringTask.RecurrenceType> recurrenceBox =
                new JComboBox<>(RecurringTask.RecurrenceType.values());

        JTextField intervalField = new JTextField(
                existing == null ? "1"
                        : String.valueOf(existing.getIntervalValue()));

        DatePickerField startDateField = new DatePickerField(
                existing == null ? LocalDate.now().toString()
                        : existing.getStartDate().toString());

        DatePickerField endDateField = new DatePickerField(
                existing == null || existing.getEndDate() == null
                        ? "" : existing.getEndDate().toString());

        TimePickerField startTimeField = new TimePickerField(
                existing == null || existing.getStartTime() == null
                        ? "" : existing.getStartTime().toString());

        TimePickerField endTimeField = new TimePickerField(
                existing == null || existing.getEndTime() == null
                        ? "" : existing.getEndTime().toString());

        JComboBox<Task.Priority> priorityBox =
                new JComboBox<>(Task.Priority.values());

        JTextField categoryField = new JTextField(
                existing == null ? "OTHER" : existing.getCategory());

        if (existing != null) {
            recurrenceBox.setSelectedItem(existing.getRecurrenceType());
            priorityBox.setSelectedItem(existing.getPriority());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

        form.add(new JLabel("Title *"));
        form.add(titleField);

        form.add(new JLabel("Description"));
        form.add(descriptionField);

        form.add(new JLabel("Repeat Type"));
        form.add(recurrenceBox);

        form.add(new JLabel("Repeat Interval *"));
        form.add(intervalField);

        form.add(new JLabel("Start Date *"));
        form.add(startDateField);

        form.add(new JLabel("End Date (optional)"));
        form.add(endDateField);

        form.add(new JLabel("Start Time"));
        form.add(startTimeField);

        form.add(new JLabel("End Time"));
        form.add(endTimeField);

        form.add(new JLabel("Priority"));
        form.add(priorityBox);

        form.add(new JLabel("Category"));
        form.add(categoryField);

        while (true) {

            int result = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    existing == null
                            ? "Add Recurring Task"
                            : "Edit Recurring Task",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return null;
            }

            try {

                String title = titleField.getText().trim();

                if (title.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Title cannot be empty.");
                }

                int interval = Integer.parseInt(
                        intervalField.getText().trim());

                if (interval <= 0) {
                    throw new IllegalArgumentException(
                            "Interval must be greater than zero.");
                }

                LocalDate startDate = LocalDate.parse(
                        startDateField.getText().trim());

                LocalDate endDate = endDateField.getText().trim().isEmpty()
                        ? null
                        : LocalDate.parse(endDateField.getText().trim());

                if (endDate != null && endDate.isBefore(startDate)) {
                    throw new IllegalArgumentException(
                            "End date cannot be before start date.");
                }

                LocalTime startTime = startTimeField.getText().trim().isEmpty()
                        ? null
                        : LocalTime.parse(startTimeField.getText().trim());

                LocalTime endTime = endTimeField.getText().trim().isEmpty()
                        ? null
                        : LocalTime.parse(endTimeField.getText().trim());

                if (startTime == null && endTime != null) {
                    throw new IllegalArgumentException(
                            "Enter a start time when using an end time.");
                }

                if (startTime != null && endTime != null
                        && !endTime.isAfter(startTime)) {
                    throw new IllegalArgumentException(
                            "End time must be after start time.");
                }

                return new RecurringTask(
                        title,
                        descriptionField.getText().trim(),
                        (RecurringTask.RecurrenceType)
                                recurrenceBox.getSelectedItem(),
                        interval,
                        startDate,
                        endDate,
                        startTime,
                        endTime,
                        (Task.Priority) priorityBox.getSelectedItem(),
                        categoryField.getText().trim().isEmpty()
                                ? "OTHER"
                                : categoryField.getText().trim()
                );

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please check your input.\n\n"
                                + "Pick a start date, and make sure the end time is after the start time.\n\n"
                                + e.getMessage(),
                        "Invalid Input",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void showError(String message, Exception e) {

        JOptionPane.showMessageDialog(
                this,
                message + "\n" + e.getMessage(),
                "LifeSync Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
