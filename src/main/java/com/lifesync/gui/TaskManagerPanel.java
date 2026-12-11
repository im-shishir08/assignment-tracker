package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.lifesync.model.Task;
import com.lifesync.repository.TaskRepository;

public class TaskManagerPanel extends JPanel {

    private final TaskRepository repository = new TaskRepository();

    private final Color BACKGROUND = Theme.BG;
    private final Color PANEL = Theme.SURFACE;
    private final Color ACCENT = Theme.ACCENT;
    private final Color TEXT = Theme.TEXT;
    private final Color MUTED = Theme.MUTED;

    private JTable taskTable;
    private DefaultTableModel tableModel;

    private JTextField searchField;
    private JComboBox<String> statusFilter;
    private JComboBox<String> priorityFilter;

    private JLabel totalLabel;
    private JLabel pendingLabel;
    private JLabel completedLabel;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("hh:mm a");

    private static final DateTimeFormatter DEADLINE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    public TaskManagerPanel() {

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

        JLabel title = new JLabel("Task Manager");
        title.setFont(Theme.font(Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Organize, track and manage your daily tasks."
        );
        subtitle.setFont(Theme.font(Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(6));
        titlePanel.add(subtitle);

        JButton addButton = createButton("+ Add New Task", ACCENT, BACKGROUND);
        addButton.addActionListener(e -> addTask());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(addButton, BorderLayout.EAST);

        return header;
    }

    // ================= MAIN CONTENT =================

    private JPanel createMainContent() {

        JPanel main = new JPanel(new BorderLayout(0, 18));
        main.setBackground(BACKGROUND);

        main.add(createStatistics(), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(BACKGROUND);

        center.add(createFilters(), BorderLayout.NORTH);
        center.add(createTaskTable(), BorderLayout.CENTER);

        main.add(center, BorderLayout.CENTER);

        return main;
    }

    // ================= STATISTICS =================

    private JPanel createStatistics() {

        JPanel stats = new JPanel(new GridLayout(1, 3, 15, 0));
        stats.setBackground(BACKGROUND);

        totalLabel = new JLabel("0");
        pendingLabel = new JLabel("0");
        completedLabel = new JLabel("0");

        stats.add(createStatCard("TOTAL TASKS", totalLabel, ACCENT));
        stats.add(createStatCard("PENDING", pendingLabel,
                Theme.WARNING));
        stats.add(createStatCard("COMPLETED", completedLabel,
                Theme.SUCCESS));

        return stats;
    }

    private JPanel createStatCard(String heading, JLabel value, Color color) {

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

    // ================= FILTERS =================

    private JPanel createFilters() {

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filters.setBackground(BACKGROUND);

        searchField = new JTextField(18);
        searchField.setPreferredSize(new Dimension(200, 34));
        searchField.setToolTipText("Search task by title");

        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {

            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                refreshTasks();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                refreshTasks();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                refreshTasks();
            }
        });

        statusFilter = new JComboBox<>(new String[]{
                "All Status",
                "PENDING",
                "IN_PROGRESS",
                "COMPLETED",
                "CANCELLED"
        });

        priorityFilter = new JComboBox<>(new String[]{
                "All Priorities",
                "LOW",
                "MEDIUM",
                "HIGH"
        });

        styleCombo(statusFilter);
        styleCombo(priorityFilter);

        statusFilter.addActionListener(e -> refreshTasks());
        priorityFilter.addActionListener(e -> refreshTasks());

        JButton refreshButton = createButton("Refresh", PANEL, TEXT);
        refreshButton.addActionListener(e -> refreshTasks());

        filters.add(new JLabel("Search:"));
        filters.add(searchField);
        filters.add(statusFilter);
        filters.add(priorityFilter);
        filters.add(refreshButton);

        for (Component component : filters.getComponents()) {
            if (component instanceof JLabel label) {
                label.setForeground(TEXT);
            }
        }

        return filters;
    }

    // ================= TASK TABLE =================

    private JPanel createTaskTable() {

        JPanel container = new JPanel(new BorderLayout());
        container.setBackground(PANEL);

        String[] columns = {
                "ID",
                "Task Title",
                "Date",
                "Time",
                "Priority",
                "Category",
                "Status",
                "Deadline"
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
        taskTable.getColumnModel().getColumn(1).setPreferredWidth(170);
        taskTable.getColumnModel().getColumn(7).setPreferredWidth(150);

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

        JButton editButton = createButton("Edit Task", PANEL, ACCENT);
        JButton deleteButton = createButton(
                "Delete Task",
                Theme.DANGER,
                Theme.ON_ACCENT
        );

        editButton.addActionListener(e -> editTask());
        deleteButton.addActionListener(e -> deleteTask());

        actions.add(editButton);
        actions.add(deleteButton);

        return actions;
    }

    // ================= ADD TASK =================

    private void addTask() {

        Task task = showTaskDialog(null);

        if (task == null) {
            return;
        }

        try {
            repository.save(task);

            JOptionPane.showMessageDialog(
                    this,
                    "Task added successfully!"
            );

            refreshTasks();

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // ================= EDIT TASK =================

    private void editTask() {

        Task selectedTask = getSelectedTask();

        if (selectedTask == null) {
            return;
        }

        Task updatedTask = showTaskDialog(selectedTask);

        if (updatedTask == null) {
            return;
        }

        updatedTask.setId(selectedTask.getId());

        try {

            boolean success = repository.update(updatedTask);

            if (success) {
                JOptionPane.showMessageDialog(
                        this,
                        "Task updated successfully!"
                );
            }

            refreshTasks();

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // ================= DELETE TASK =================

    private void deleteTask() {

        Task task = getSelectedTask();

        if (task == null) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this task?\n\n"
                        + task.getTitle(),
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            repository.delete(task.getId());

            JOptionPane.showMessageDialog(
                    this,
                    "Task deleted successfully!"
            );

            refreshTasks();

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // ================= TASK FORM =================

    private Task showTaskDialog(Task existingTask) {

        boolean editing = existingTask != null;

        JTextField titleField = new JTextField(
                editing ? existingTask.getTitle() : ""
        );

        JTextArea descriptionArea = new JTextArea(
                editing ? safe(existingTask.getDescription()) : "", 3, 20
        );

        DatePickerField dateField = new DatePickerField(
                editing ? existingTask.getTaskDate().toString()
                        : LocalDate.now().toString()
        );

        TimePickerField startField = new TimePickerField(
                editing ? safeTime(existingTask.getStartTime()) : ""
        );

        TimePickerField endField = new TimePickerField(
                editing ? safeTime(existingTask.getEndTime()) : ""
        );

        DateTimePickerField deadlineField = new DateTimePickerField(
                editing ? safeDeadline(existingTask.getDeadline()) : ""
        );

        JComboBox<Task.Priority> priorityBox =
                new JComboBox<>(Task.Priority.values());

        JComboBox<Task.Status> statusBox =
                new JComboBox<>(Task.Status.values());

        JTextField categoryField = new JTextField(
                editing ? safe(existingTask.getCategory()) : ""
        );

        JTextArea notesArea = new JTextArea(
                editing ? safe(existingTask.getNotes()) : "", 3, 20
        );

        if (editing) {
            priorityBox.setSelectedItem(existingTask.getPriority());
            statusBox.setSelectedItem(existingTask.getStatus());
        } else {
            priorityBox.setSelectedItem(Task.Priority.MEDIUM);
            statusBox.setSelectedItem(Task.Status.PENDING);
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 9));
        form.setBackground(PANEL);
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        addFormField(form, "Task Title *", titleField);
        addFormField(form, "Task Date *", dateField);
        addFormField(form, "Start Time", startField);
        addFormField(form, "End Time", endField);
        addFormField(form, "Deadline", deadlineField);
        addFormField(form, "Priority", priorityBox);
        addFormField(form, "Category", categoryField);
        addFormField(form, "Status", statusBox);
        addFormField(form, "Description", new JScrollPane(descriptionArea));
        addFormField(form, "Notes", new JScrollPane(notesArea));

        JScrollPane scroll = new JScrollPane(form);
        scroll.setPreferredSize(new Dimension(510, 450));

        int result = JOptionPane.showConfirmDialog(
                this,
                scroll,
                editing ? "Edit Task" : "Add New Task",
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
                        "Task title cannot be empty."
                );
            }

            LocalDate taskDate = LocalDate.parse(
                    dateField.getText().trim()
            );

            LocalTime startTime = parseTime(startField.getText());
            LocalTime endTime = parseTime(endField.getText());

            if (startTime != null && endTime != null
                    && !endTime.isAfter(startTime)) {
                throw new IllegalArgumentException(
                        "End time must be after start time."
                );
            }

            LocalDateTime deadline = parseDeadline(
                    deadlineField.getText()
            );

            return new Task(
                    title,
                    descriptionArea.getText().trim(),
                    taskDate,
                    startTime,
                    endTime,
                    deadline,
                    (Task.Priority) priorityBox.getSelectedItem(),
                    categoryField.getText().trim(),
                    (Task.Status) statusBox.getSelectedItem(),
                    notesArea.getText().trim()
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid task information!\n\n"
                            + ex.getMessage()
                            + "\n\nPlease check the date and time.",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE
            );

            return null;
        }
    }

    // ================= FORM HELPERS =================

    private void addFormField(JPanel panel, String label, Component field) {

        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setForeground(TEXT);

        panel.add(fieldLabel);
        panel.add(field);
    }

    private LocalTime parseTime(String value) {

        value = value.trim();

        return value.isEmpty()
                ? null
                : LocalTime.parse(value);
    }

    private LocalDateTime parseDeadline(String value) {

        value = value.trim();

        return value.isEmpty()
                ? null
                : LocalDateTime.parse(
                        value,
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                );
    }

    // ================= LOAD TASKS =================

    public void refreshTasks() {

        if (tableModel == null) {
            return;
        }

        try {

            String keyword = searchField == null
                    ? ""
                    : searchField.getText().trim();

            List<Task> tasks = keyword.isEmpty()
                    ? repository.findAll()
                    : repository.search(keyword);

            tableModel.setRowCount(0);

            int total = 0;
            int pending = 0;
            int completed = 0;

            for (Task task : tasks) {

                total++;

                if (task.getStatus() == Task.Status.PENDING) {
                    pending++;
                }

                if (task.getStatus() == Task.Status.COMPLETED) {
                    completed++;
                }

                String selectedStatus = statusFilter == null
                        ? "All Status"
                        : (String) statusFilter.getSelectedItem();

                String selectedPriority = priorityFilter == null
                        ? "All Priorities"
                        : (String) priorityFilter.getSelectedItem();

                if (!"All Status".equals(selectedStatus)
                        && !task.getStatus().name().equals(selectedStatus)) {
                    continue;
                }

                if (!"All Priorities".equals(selectedPriority)
                        && !task.getPriority().name().equals(selectedPriority)) {
                    continue;
                }

                String time = task.getStartTime() == null
                        ? "-"
                        : task.getStartTime().format(TIME_FORMAT);

                if (task.getEndTime() != null) {
                    time += " - " + task.getEndTime().format(TIME_FORMAT);
                }

                String deadline = task.getDeadline() == null
                        ? "-"
                        : task.getDeadline().format(DEADLINE_FORMAT);

                tableModel.addRow(new Object[]{
                        task.getId(),
                        task.getTitle(),
                        task.getTaskDate().format(DATE_FORMAT),
                        time,
                        task.getPriority(),
                        task.getCategory(),
                        task.getStatus(),
                        deadline
                });
            }

            totalLabel.setText(String.valueOf(total));
            pendingLabel.setText(String.valueOf(pending));
            completedLabel.setText(String.valueOf(completed));

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // ================= SELECTED TASK =================

    private Task getSelectedTask() {

        int selectedRow = taskTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a task first."
            );

            return null;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);

        try {
            return repository.findById(id).orElse(null);
        } catch (SQLException ex) {
            showError(ex);
            return null;
        }
    }

    // ================= UI HELPERS =================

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

    private void styleCombo(JComboBox<?> combo) {

        combo.setBackground(PANEL);
        combo.setForeground(TEXT);
        combo.setPreferredSize(new Dimension(145, 34));
        combo.setFont(Theme.font(Font.PLAIN, 12));
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String safeTime(LocalTime time) {
        return time == null ? "" : time.toString();
    }

    private String safeDeadline(LocalDateTime deadline) {
        return deadline == null
                ? ""
                : deadline.format(
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                );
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
