
package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import com.lifesync.model.Assignment;
import com.lifesync.model.Task;
import com.lifesync.repository.TaskRepository;
import com.lifesync.service.AssignmentService;

public class AssignmentPanel extends JPanel {

    private final Color BACKGROUND = Theme.BG;
    private final Color PANEL = Theme.SURFACE;
    private final Color ACCENT = Theme.ACCENT;
    private final Color TEXT = Theme.TEXT;
    private final Color MUTED = Theme.MUTED;

    private final AssignmentService assignmentService =
            new AssignmentService();

    private final TaskRepository taskRepository =
            new TaskRepository();

    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JTextField searchField;
    private JComboBox<String> statusFilter;

    private JLabel totalLabel;
    private JLabel pendingLabel;
    private JLabel submittedLabel;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final DateTimeFormatter dateTimeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public AssignmentPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(createHeader(), BorderLayout.NORTH);
        add(createTableSection(), BorderLayout.CENTER);
        add(createBottomSection(), BorderLayout.SOUTH);

        refreshAssignments();
    }

    // Header
    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND);

        JLabel title = new JLabel("Assignment Manager");
        title.setForeground(TEXT);
        title.setFont(Theme.font(Font.BOLD, 24));

        JButton addButton = createButton("+ Add Assignment");
        addButton.addActionListener(e -> showAssignmentDialog(null));

        panel.add(title, BorderLayout.WEST);
        panel.add(addButton, BorderLayout.EAST);

        return panel;
    }

    // Table section
    private JPanel createTableSection() {

        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(BACKGROUND);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterPanel.setBackground(BACKGROUND);

        searchField = new JTextField(18);
        searchField.setBackground(PANEL);
        searchField.setForeground(TEXT);
        searchField.setCaretColor(TEXT);
        // Use the field's own rounded outline; no extra box around it.
        searchField.putClientProperty("JTextField.placeholderText", "Search assignments");
        searchField.putClientProperty("JTextField.showClearButton", true);
        searchField.setToolTipText("Search");

        statusFilter = new JComboBox<>(new String[]{
                "ALL", "NOT_SUBMITTED", "SUBMITTED", "GRADED"
        });

        statusFilter.setBackground(PANEL);
        statusFilter.setForeground(TEXT);

        searchField.addActionListener(e -> applyFilters());
        searchField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
                    public void insertUpdate(javax.swing.event.DocumentEvent e) {
                        applyFilters();
                    }
                    public void removeUpdate(javax.swing.event.DocumentEvent e) {
                        applyFilters();
                    }
                    public void changedUpdate(javax.swing.event.DocumentEvent e) {
                        applyFilters();
                    }
                }
        );

        statusFilter.addActionListener(e -> applyFilters());

        filterPanel.add(searchField);
        filterPanel.add(statusFilter);

        String[] columns = {
                "ID", "Title", "Subject", "Course Code",
                "Deadline", "Status", "Total Marks", "Obtained Marks"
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
        table.setRowHeight(32);
        table.setFont(Theme.font(Font.PLAIN, 13));
        table.getTableHeader().setBackground(PANEL);
        table.getTableHeader().setForeground(ACCENT);
        table.getTableHeader().setFont(
                Theme.font(Font.BOLD, 12)
        );

        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(PANEL);
        scrollPane.setBorder(RoundedBorder.of(
                Theme.BORDER
        ));

        panel.add(filterPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // Bottom section
    private JPanel createBottomSection() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(BACKGROUND);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        statsPanel.setBackground(BACKGROUND);

        totalLabel = new JLabel("Total: 0");
        pendingLabel = new JLabel("Pending: 0");
        submittedLabel = new JLabel("Submitted: 0");

        statsPanel.add(createStatCard(totalLabel));
        statsPanel.add(createStatCard(pendingLabel));
        statsPanel.add(createStatCard(submittedLabel));

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(BACKGROUND);

        JButton editButton = createButton("Edit");
        JButton deleteButton = createButton("Delete");
        JButton refreshButton = createButton("Refresh");

        editButton.addActionListener(e -> editSelectedAssignment());
        deleteButton.addActionListener(e -> deleteSelectedAssignment());
        refreshButton.addActionListener(e -> refreshAssignments());

        actionPanel.add(editButton);
        actionPanel.add(deleteButton);
        actionPanel.add(refreshButton);

        panel.add(statsPanel, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createStatCard(JLabel label) {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 5, 12, 5));

        label.setForeground(ACCENT);
        label.setFont(Theme.font(Font.BOLD, 15));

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

    // Add / Edit dialog
    private void showAssignmentDialog(Assignment existing) {

        JTextField titleField = new JTextField();
        JTextField descriptionField = new JTextField();
        JTextField subjectField = new JTextField();
        JTextField courseCodeField = new JTextField();
        DatePickerField deadlineDateField = new DatePickerField();
        TimePickerField deadlineTimeField = new TimePickerField();
        DateTimePickerField submissionDateField = new DateTimePickerField();
        JTextField totalMarksField = new JTextField();
        JTextField obtainedMarksField = new JTextField();
        JTextField instructionsField = new JTextField();

        JComboBox<Assignment.SubmissionStatus> statusBox =
                new JComboBox<>(Assignment.SubmissionStatus.values());

        if (existing != null) {

            try {
                Optional<Task> optionalTask =
                        taskRepository.findById(existing.getTaskId());

                if (optionalTask.isPresent()) {

                    Task task = optionalTask.get();

                    titleField.setText(task.getTitle());
                    descriptionField.setText(task.getDescription());

                    if (task.getDeadline() != null) {
                        deadlineDateField.setText(
                                task.getDeadline().toLocalDate().format(dateFormatter)
                        );
                        deadlineTimeField.setText(
                                task.getDeadline().toLocalTime().format(
                                        DateTimeFormatter.ofPattern("HH:mm")
                                )
                        );
                    }
                }

            } catch (Exception ex) {
                showError(ex);
                return;
            }

            subjectField.setText(existing.getSubject());
            courseCodeField.setText(existing.getCourseCode());

            if (existing.getSubmissionDate() != null) {
                submissionDateField.setText(
                        existing.getSubmissionDate().format(dateTimeFormatter)
                );
            }

            totalMarksField.setText(
                    existing.getTotalMarks() == null
                            ? ""
                            : existing.getTotalMarks().toString()
            );

            obtainedMarksField.setText(
                    existing.getObtainedMarks() == null
                            ? ""
                            : existing.getObtainedMarks().toString()
            );

            instructionsField.setText(existing.getInstructions());
            statusBox.setSelectedItem(existing.getSubmissionStatus());
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

        form.add(new JLabel("Assignment Title:"));
        form.add(titleField);

        form.add(new JLabel("Description:"));
        form.add(descriptionField);

        form.add(new JLabel("Subject:"));
        form.add(subjectField);

        form.add(new JLabel("Course Code:"));
        form.add(courseCodeField);

        form.add(new JLabel("Deadline Date:"));
        form.add(deadlineDateField);

        form.add(new JLabel("Deadline Time:"));
        form.add(deadlineTimeField);

        form.add(new JLabel("Submission Date:"));
        form.add(submissionDateField);

        form.add(new JLabel("Submission Status:"));
        form.add(statusBox);

        form.add(new JLabel("Total Marks:"));
        form.add(totalMarksField);

        form.add(new JLabel("Obtained Marks:"));
        form.add(obtainedMarksField);

        form.add(new JLabel("Instructions:"));
        form.add(instructionsField);

        int result = JOptionPane.showConfirmDialog(
                this,
                new JScrollPane(form),
                existing == null ? "Add Assignment" : "Edit Assignment",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String title = titleField.getText().trim();
            String subject = subjectField.getText().trim();

            if (title.isEmpty() || subject.isEmpty()) {
                throw new IllegalArgumentException(
                        "Assignment Title and Subject are required."
                );
            }

            LocalDate deadlineDate =
                    LocalDate.parse(deadlineDateField.getText().trim());

            LocalTime deadlineTime =
                    LocalTime.parse(deadlineTimeField.getText().trim());

            LocalDateTime deadline =
                    LocalDateTime.of(deadlineDate, deadlineTime);

            LocalDateTime submissionDate = null;

            if (!submissionDateField.getText().trim().isEmpty()) {
                submissionDate = LocalDateTime.parse(
                        submissionDateField.getText().trim(),
                        dateTimeFormatter
                );
            }

            Double totalMarks = parseOptionalDouble(totalMarksField.getText());
            Double obtainedMarks = parseOptionalDouble(obtainedMarksField.getText());

            if (existing == null) {

                Task task = new Task(
                        title,
                        descriptionField.getText().trim(),
                        deadlineDate,
                        null,
                        null,
                        deadline,
                        Task.Priority.MEDIUM,
                        "Assignment",
                        Task.Status.PENDING,
                        instructionsField.getText().trim()
                );

                // Save task first and get its generated ID
                int taskId = taskRepository.save(task);

                Assignment assignment = new Assignment(
                        taskId,
                        subject,
                        courseCodeField.getText().trim(),
                        submissionDate,
                        totalMarks,
                        obtainedMarks,
                        instructionsField.getText().trim()
                );

                assignment.setSubmissionStatus(
                        (Assignment.SubmissionStatus) statusBox.getSelectedItem()
                );

                assignmentService.addAssignment(assignment);

            } else {

                Task oldTask = taskRepository.findById(
                        existing.getTaskId()
                ).orElseThrow(() ->
                        new IllegalArgumentException("Linked task not found.")
                );

                Task updatedTask = new Task(
                        title,
                        descriptionField.getText().trim(),
                        deadlineDate,
                        oldTask.getStartTime(),
                        oldTask.getEndTime(),
                        deadline,
                        oldTask.getPriority(),
                        oldTask.getCategory(),
                        oldTask.getStatus(),
                        instructionsField.getText().trim()
                );

                updatedTask.setId(oldTask.getId());

                taskRepository.update(updatedTask);

                existing.setSubject(subject);
                existing.setCourseCode(courseCodeField.getText().trim());
                existing.setSubmissionDate(submissionDate);
                existing.setTotalMarks(totalMarks);
                existing.setObtainedMarks(obtainedMarks);
                existing.setInstructions(instructionsField.getText().trim());
                existing.setSubmissionStatus(
                        (Assignment.SubmissionStatus) statusBox.getSelectedItem()
                );

                assignmentService.updateAssignment(existing);
            }

            refreshAssignments();

            JOptionPane.showMessageDialog(
                    this,
                    "Assignment saved successfully!"
            );

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private Double parseOptionalDouble(String value) {

        if (value == null || value.trim().isEmpty()) {
            return null;
        }

        return Double.parseDouble(value.trim());
    }

    // Edit selected row
    private void editSelectedAssignment() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an assignment.");
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);

        try {
            Optional<Assignment> assignment =
                    assignmentService.getAssignmentById(id);

            if (assignment.isPresent()) {
                showAssignmentDialog(assignment.get());
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // Delete selected row
    private void deleteSelectedAssignment() {

        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an assignment.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this assignment?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        int modelRow = table.convertRowIndexToModel(selectedRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);

        try {

            Assignment assignment = assignmentService
                    .getAssignmentById(id)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Assignment not found.")
                    );

            // Delete assignment first, then its linked task
            assignmentService.deleteAssignment(id);

            if (assignment.getTaskId() != null) {
                taskRepository.delete(assignment.getTaskId());
            }

            refreshAssignments();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // Refresh table and statistics
    public void refreshAssignments() {

        try {

            List<Assignment> assignments =
                    assignmentService.getAllAssignments();

            tableModel.setRowCount(0);

            int total = assignments.size();
            int pending = 0;
            int submitted = 0;

            for (Assignment assignment : assignments) {

                String title = "Task unavailable";
                String deadline = "-";

                if (assignment.getTaskId() != null) {

                    Optional<Task> task =
                            taskRepository.findById(assignment.getTaskId());

                    if (task.isPresent()) {

                        title = task.get().getTitle();

                        if (task.get().getDeadline() != null) {
                            deadline = task.get().getDeadline().format(
                                    dateTimeFormatter
                            );
                        }
                    }
                }

                Assignment.SubmissionStatus status =
                        assignment.getSubmissionStatus();

                if (status == Assignment.SubmissionStatus.NOT_SUBMITTED) {
                    pending++;
                } else {
                    submitted++;
                }

                tableModel.addRow(new Object[]{
                        assignment.getId(),
                        title,
                        assignment.getSubject(),
                        assignment.getCourseCode(),
                        deadline,
                        status,
                        assignment.getTotalMarks(),
                        assignment.getObtainedMarks()
                });
            }

            totalLabel.setText("Total: " + total);
            pendingLabel.setText("Pending: " + pending);
            submittedLabel.setText("Submitted / Graded: " + submitted);

            applyFilters();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // Search and status filtering
    private void applyFilters() {

        if (sorter == null) {
            return;
        }

        String keyword = searchField.getText().trim();
        String status = statusFilter.getSelectedItem().toString();

        RowFilter<DefaultTableModel, Object> filter =
                new RowFilter<>() {

                    @Override
                    public boolean include(
                            Entry<? extends DefaultTableModel,
                            ? extends Object> entry) {

                        boolean matchesSearch = keyword.isEmpty();

                        for (int i = 1; i < entry.getValueCount(); i++) {
                            Object value = entry.getValue(i);

                            if (value != null &&
                                    value.toString().toLowerCase()
                                            .contains(keyword.toLowerCase())) {
                                matchesSearch = true;
                                break;
                            }
                        }

                        boolean matchesStatus =
                                status.equals("ALL") ||
                                entry.getValue(5).toString().equals(status);

                        return matchesSearch && matchesStatus;
                    }
                };

        sorter.setRowFilter(filter);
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
