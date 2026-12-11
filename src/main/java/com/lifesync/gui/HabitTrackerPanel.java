
package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import com.lifesync.model.Habit;
import com.lifesync.repository.HabitRepository;
import com.lifesync.service.HabitService;

public class HabitTrackerPanel extends JPanel {

    private final Color BACKGROUND = Theme.BG;
    private final Color PANEL = Theme.SURFACE;
    private final Color ACCENT = Theme.ACCENT;
    private final Color TEXT = Theme.TEXT;

    private final HabitService service = new HabitService();
    private final HabitRepository repository = new HabitRepository();

    private JTable table;
    private DefaultTableModel tableModel;

    private JLabel totalLabel;
    private JLabel completedLabel;
    private JLabel progressLabel;

    private JComboBox<String> filterBox;

    public HabitTrackerPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createHeader(), BorderLayout.NORTH);
        add(createTableSection(), BorderLayout.CENTER);
        add(createBottomSection(), BorderLayout.SOUTH);

        refreshHabits();
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND);

        JLabel title = new JLabel("Habit Tracker");
        title.setForeground(TEXT);
        title.setFont(Theme.font(Font.BOLD, 24));

        JButton addButton = createButton("+ Add Habit");
        addButton.addActionListener(e -> showHabitDialog(null));

        panel.add(title, BorderLayout.WEST);
        panel.add(addButton, BorderLayout.EAST);

        return panel;
    }

    private JPanel createTableSection() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBackground(BACKGROUND);

        filterBox = new JComboBox<>(
                new String[]{"ALL", "ACTIVE", "INACTIVE"}
        );

        filterBox.addActionListener(e -> refreshHabits());

        filterPanel.add(new JLabel("Filter:"));
        filterPanel.add(filterBox);

        String[] columns = {
                "ID", "Habit", "Frequency", "Target",
                "Today's Progress", "Current Streak",
                "Best Streak", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new HoverTable(tableModel);
        table.setBackground(PANEL);
        table.setForeground(TEXT);
        table.setSelectionBackground(Theme.SELECTION);
        table.setSelectionForeground(TEXT);
        table.setGridColor(Theme.BORDER);
        table.setRowHeight(34);
        table.setFont(Theme.font(Font.PLAIN, 13));

        table.getTableHeader().setBackground(PANEL);
        table.getTableHeader().setForeground(ACCENT);
        table.getTableHeader().setFont(
                Theme.font(Font.BOLD, 12)
        );

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(PANEL);

        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createBottomSection() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        statsPanel.setBackground(BACKGROUND);

        totalLabel = new JLabel("Total Habits: 0");
        completedLabel = new JLabel("Completed Today: 0");
        progressLabel = new JLabel("Daily Progress: 0%");

        statsPanel.add(createStatCard(totalLabel));
        statsPanel.add(createStatCard(completedLabel));
        statsPanel.add(createStatCard(progressLabel));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setBackground(BACKGROUND);

        JButton completeButton = createButton("Update Progress");
        JButton editButton = createButton("Edit");
        JButton deleteButton = createButton("Delete");
        JButton historyButton = createButton("History");
        JButton refreshButton = createButton("Refresh");

        completeButton.addActionListener(e -> updateProgress());
        editButton.addActionListener(e -> editSelectedHabit());
        deleteButton.addActionListener(e -> deleteSelectedHabit());
        historyButton.addActionListener(e -> showHistory());
        refreshButton.addActionListener(e -> refreshHabits());

        actions.add(completeButton);
        actions.add(editButton);
        actions.add(deleteButton);
        actions.add(historyButton);
        actions.add(refreshButton);

        panel.add(statsPanel, BorderLayout.CENTER);
        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStatCard(JLabel label) {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 5, 12, 5));

        label.setForeground(ACCENT);
        label.setFont(Theme.font(Font.BOLD, 14));

        panel.add(label);

        return panel;
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);
        button.setBackground(PANEL);
        button.setForeground(ACCENT);
        button.setFocusPainted(false);
        button.setFont(Theme.font(Font.BOLD, 12));

        return button;
    }

    private void showHabitDialog(Habit existing) {

        JTextField nameField = new JTextField();
        JTextField descriptionField = new JTextField();

        JComboBox<Habit.Frequency> frequencyBox =
                new JComboBox<>(Habit.Frequency.values());

        JSpinner targetSpinner = new JSpinner(
                new SpinnerNumberModel(1, 1, 100, 1)
        );

        if (existing != null) {
            nameField.setText(existing.getName());
            descriptionField.setText(existing.getDescription());
            frequencyBox.setSelectedItem(existing.getFrequency());
            targetSpinner.setValue(existing.getTargetCount());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        form.add(new JLabel("Habit Name:"));
        form.add(nameField);

        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        form.add(new JLabel("Frequency:"));
        form.add(frequencyBox);

        form.add(new JLabel("Target Count:"));
        form.add(targetSpinner);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                existing == null ? "Add Habit" : "Edit Habit",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String name = nameField.getText().trim();

            if (name.isEmpty()) {
                throw new IllegalArgumentException(
                        "Habit name is required."
                );
            }

            Habit habit = new Habit(
                    name,
                    descriptionField.getText().trim(),
                    (Habit.Frequency) frequencyBox.getSelectedItem(),
                    (Integer) targetSpinner.getValue()
            );

            if (existing == null) {
                service.addHabit(habit);
            } else {
                habit.setId(existing.getId());
                habit.setActive(existing.isActive());
                service.updateHabit(habit);
            }

            refreshHabits();

            JOptionPane.showMessageDialog(
                    this,
                    "Habit saved successfully!"
            );

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void editSelectedHabit() {

        int id = getSelectedHabitId();

        if (id == -1) {
            return;
        }

        try {

            Optional<Habit> habit = service.getHabitById(id);

            if (habit.isPresent()) {
                showHabitDialog(habit.get());
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteSelectedHabit() {

        int id = getSelectedHabitId();

        if (id == -1) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete this habit and its completion history?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.deleteHabit(id);
            refreshHabits();
        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void updateProgress() {

        int id = getSelectedHabitId();

        if (id == -1) {
            return;
        }

        try {

            Habit habit = service.getHabitById(id)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Habit not found.")
                    );

            int current = service.getTodayCompletionCount(id);

            JSpinner countSpinner = new JSpinner(
                    new SpinnerNumberModel(
                            current, 0, habit.getTargetCount(), 1
                    )
            );

            JTextField noteField = new JTextField();

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

            form.add(new JLabel("Completed Count:"));
            form.add(countSpinner);

            form.add(new JLabel("Note:"));
            form.add(noteField);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    form,
                    "Update Today's Progress",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {

                service.updateDailyCompletion(
                        id,
                        LocalDate.now(),
                        (Integer) countSpinner.getValue(),
                        noteField.getText().trim()
                );

                refreshHabits();
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void showHistory() {

        int id = getSelectedHabitId();

        if (id == -1) {
            return;
        }

        try {

            List<HabitRepository.HabitLog> logs =
                    repository.getAllLogs(id);

            if (logs.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "No completion history found."
                );
                return;
            }

            StringBuilder history = new StringBuilder();

            for (HabitRepository.HabitLog log : logs) {

                history.append(log.getLogDate())
                        .append(" | ")
                        .append(log.getCompletedCount())
                        .append(" completed");

                if (log.getNote() != null &&
                        !log.getNote().isBlank()) {

                    history.append(" | ").append(log.getNote());
                }

                history.append("\n");
            }

            JTextArea area = new JTextArea(history.toString(), 15, 35);
            area.setEditable(false);

            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(area),
                    "Habit History",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private int getSelectedHabitId() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a habit first."
            );

            return -1;
        }

        selectedRow = table.convertRowIndexToModel(selectedRow);

        return (int) tableModel.getValueAt(selectedRow, 0);
    }

    public void refreshHabits() {

        if (tableModel == null) {
            return;
        }

        try {

            List<Habit> habits = service.getAllHabits();

            tableModel.setRowCount(0);

            int total = 0;
            int completed = 0;
            int totalProgress = 0;

            String filter = filterBox.getSelectedItem().toString();

            for (Habit habit : habits) {

                if (filter.equals("ACTIVE") && !habit.isActive()) {
                    continue;
                }

                if (filter.equals("INACTIVE") && habit.isActive()) {
                    continue;
                }

                total++;

                int count = service.getTodayCompletionCount(habit.getId());
                int progress = service.getTodayProgress(habit.getId());

                int currentStreak = service.getCurrentStreak(habit.getId());
                int bestStreak = service.getBestStreak(habit.getId());

                if (count >= habit.getTargetCount()) {
                    completed++;
                }

                totalProgress += progress;

                tableModel.addRow(new Object[]{
                        habit.getId(),
                        habit.getName(),
                        habit.getFrequency(),
                        habit.getTargetCount(),
                        progress + "%",
                        currentStreak,
                        bestStreak,
                        habit.isActive() ? "ACTIVE" : "INACTIVE"
                });
            }

            totalLabel.setText("Total Habits: " + total);
            completedLabel.setText("Completed Today: " + completed);

            int averageProgress =
                    total == 0 ? 0 : totalProgress / total;

            progressLabel.setText(
                    "Daily Progress: " + averageProgress + "%"
            );

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void showError(Exception ex) {

        JOptionPane.showMessageDialog(
                this,
                ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
