package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import com.lifesync.model.Task;
import com.lifesync.repository.TaskRepository;

public class DailyPlannerPanel extends JPanel {

    private final TaskRepository repository = new TaskRepository();

    private final Color BACKGROUND = Theme.BG;
    private final Color PANEL = Theme.SURFACE;
    private final Color ACCENT = Theme.ACCENT;
    private final Color TEXT = Theme.TEXT;
    private final Color MUTED = Theme.MUTED;

    private LocalDate selectedDate = LocalDate.now();

    private JLabel dateLabel;
    private JLabel totalLabel;
    private JLabel pendingLabel;
    private JLabel completedLabel;

    private JTable taskTable;
    private DefaultTableModel tableModel;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy");

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a");

    public DailyPlannerPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        refreshTasks();
    }

    // ================= HEADER =================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setBackground(BACKGROUND);

        JLabel title = new JLabel("Daily Planner");
        title.setFont(Theme.font(Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Plan your day and keep track of your daily tasks."
        );
        subtitle.setFont(Theme.font(Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(6));
        titlePanel.add(subtitle);

        JButton refreshButton = createButton("Refresh", PANEL, TEXT);
        refreshButton.addActionListener(e -> refreshTasks());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);

        return header;
    }

    // ================= MAIN CONTENT =================

    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setBackground(BACKGROUND);

        main.add(createDateNavigation(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 18));
        center.setBackground(BACKGROUND);

        center.add(createStatistics(), BorderLayout.NORTH);
        center.add(createTaskTable(), BorderLayout.CENTER);

        main.add(center, BorderLayout.CENTER);

        return main;
    }

    // ================= DATE NAVIGATION =================

    private JPanel createDateNavigation() {

        JPanel navigation = new JPanel(new BorderLayout());
        navigation.setBackground(PANEL);
        navigation.setBorder(
                BorderFactory.createEmptyBorder(15, 18, 15, 18)
        );

        JButton previousButton = createButton("< Previous", PANEL, TEXT);
        JButton nextButton = createButton("Next >", PANEL, TEXT);
        JButton todayButton = createButton("Today", ACCENT, BACKGROUND);

        dateLabel = new JLabel();
        dateLabel.setForeground(TEXT);
        dateLabel.setFont(Theme.font(Font.BOLD, 18));
        dateLabel.setHorizontalAlignment(SwingConstants.CENTER);

        previousButton.addActionListener(e -> {
            selectedDate = selectedDate.minusDays(1);
            refreshTasks();
        });

        nextButton.addActionListener(e -> {
            selectedDate = selectedDate.plusDays(1);
            refreshTasks();
        });

        todayButton.addActionListener(e -> {
            selectedDate = LocalDate.now();
            refreshTasks();
        });

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        left.setBackground(PANEL);
        left.add(previousButton);
        left.add(todayButton);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        right.setBackground(PANEL);
        right.add(nextButton);

        navigation.add(left, BorderLayout.WEST);
        navigation.add(dateLabel, BorderLayout.CENTER);
        navigation.add(right, BorderLayout.EAST);

        return navigation;
    }

    // ================= STATISTICS =================

    private JPanel createStatistics() {

        JPanel stats = new JPanel(new GridLayout(1, 3, 15, 0));
        stats.setBackground(BACKGROUND);

        totalLabel = new JLabel("0");
        pendingLabel = new JLabel("0");
        completedLabel = new JLabel("0");

        stats.add(createStatCard("TOTAL TASKS", totalLabel, ACCENT));

        stats.add(createStatCard(
                "PENDING",
                pendingLabel,
                Theme.WARNING
        ));

        stats.add(createStatCard(
                "COMPLETED",
                completedLabel,
                Theme.SUCCESS
        ));

        return stats;
    }

    private JPanel createStatCard(
            String heading, JLabel value, Color color) {

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(PANEL);
        card.setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        JLabel title = new JLabel(heading);
        title.setForeground(MUTED);
        title.setFont(Theme.font(Font.BOLD, 11));

        value.setForeground(color);
        value.setFont(Theme.font(Font.BOLD, 27));

        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(value);

        return card;
    }

    // ================= TASK TABLE =================

    private JPanel createTaskTable() {

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(PANEL);

        String[] columns = {
                "ID",
                "Task Title",
                "Time",
                "Priority",
                "Category",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        taskTable = new HoverTable(tableModel);

        taskTable.setRowHeight(42);
        taskTable.setFont(Theme.font(Font.PLAIN, 12));
        taskTable.setForeground(TEXT);
        taskTable.setBackground(PANEL);
        taskTable.setSelectionBackground(Theme.SELECTION);
        taskTable.setSelectionForeground(Theme.TEXT);
        taskTable.setGridColor(Theme.BORDER);
        taskTable.setShowVerticalLines(false);
        taskTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        taskTable.getTableHeader().setBackground(
                Theme.SURFACE_ALT
        );

        taskTable.getTableHeader().setForeground(TEXT);
        taskTable.getTableHeader().setFont(
                Theme.font(Font.BOLD, 12)
        );

        taskTable.getColumnModel().getColumn(0).setPreferredWidth(40);
        taskTable.getColumnModel().getColumn(1).setPreferredWidth(200);

        JScrollPane scrollPane = new JScrollPane(taskTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(PANEL);

        container.add(scrollPane, BorderLayout.CENTER);
        container.add(createActionButtons(), BorderLayout.SOUTH);

        return container;
    }

    // ================= ACTION BUTTONS =================

    private JPanel createActionButtons() {

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 10, 12)
        );

        actions.setBackground(PANEL);

        JButton completeButton = createButton(
                "Mark as Completed",
                ACCENT,
                BACKGROUND
        );

        completeButton.addActionListener(e -> markAsCompleted());

        actions.add(completeButton);

        return actions;
    }

    // ================= MARK COMPLETED =================

    private void markAsCompleted() {

        int selectedRow = taskTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a task first."
            );
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);

        try {

            Task task = repository.findById(id).orElse(null);

            if (task == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Task not found."
                );
                refreshTasks();
                return;
            }

            if (task.getStatus() == Task.Status.COMPLETED) {
                JOptionPane.showMessageDialog(
                        this,
                        "This task is already completed."
                );
                return;
            }

            task.setStatus(Task.Status.COMPLETED);
            repository.update(task);

            JOptionPane.showMessageDialog(
                    this,
                    "Task marked as completed!"
            );

            refreshTasks();

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // ================= LOAD TASKS =================

    public void refreshTasks() {

        if (tableModel == null) {
            return;
        }

        dateLabel.setText(
                selectedDate.format(DATE_FORMAT)
        );

        try {

            List<Task> allTasks = repository.findAll();

            List<Task> dailyTasks = allTasks.stream()
                    .filter(task ->
                            task.getTaskDate() != null
                                    && task.getTaskDate().equals(selectedDate)
                    )
                    .sorted(Comparator.comparing(
                            Task::getStartTime,
                            Comparator.nullsLast(Comparator.naturalOrder())
                    ))
                    .collect(Collectors.toList());

            tableModel.setRowCount(0);

            int total = dailyTasks.size();
            int pending = 0;
            int completed = 0;

            for (Task task : dailyTasks) {

                if (task.getStatus() == Task.Status.PENDING) {
                    pending++;
                }

                if (task.getStatus() == Task.Status.COMPLETED) {
                    completed++;
                }

                String time = formatTime(task.getStartTime());

                if (task.getEndTime() != null) {
                    time += " - " + formatTime(task.getEndTime());
                }

                tableModel.addRow(new Object[]{
                        task.getId(),
                        task.getTitle(),
                        time,
                        task.getPriority(),
                        task.getCategory(),
                        task.getStatus()
                });
            }

            totalLabel.setText(String.valueOf(total));
            pendingLabel.setText(String.valueOf(pending));
            completedLabel.setText(String.valueOf(completed));

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // ================= HELPERS =================

    private String formatTime(LocalTime time) {

        return time == null
                ? "-"
                : time.format(TIME_FORMAT);
    }

    private JButton createButton(
            String text, Color background, Color foreground) {

        JButton button = new JButton(text);

        button.setFont(Theme.font(Font.BOLD, 12));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorder(
                BorderFactory.createEmptyBorder(10, 17, 10, 17)
        );
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void showError(Exception ex) {

        JOptionPane.showMessageDialog(
                this,
                "Something went wrong:\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );

        ex.printStackTrace();
    }
}
