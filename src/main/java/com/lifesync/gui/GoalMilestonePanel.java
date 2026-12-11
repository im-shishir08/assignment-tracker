
package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.lifesync.model.Goal;
import com.lifesync.model.Milestone;
import com.lifesync.service.GoalService;

public class GoalMilestonePanel extends JPanel {

    private final Color BACKGROUND = Theme.BG;
    private final Color PANEL = Theme.SURFACE;
    private final Color ACCENT = Theme.ACCENT;
    private final Color TEXT = Theme.TEXT;
    private final Color MUTED = Theme.MUTED;

    private final GoalService service = new GoalService();

    private JTable goalTable;
    private JTable milestoneTable;

    private DefaultTableModel goalModel;
    private DefaultTableModel milestoneModel;

    private JLabel progressLabel;

    public GoalMilestonePanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        refreshGoals();
    }

    // ==================== HEADER ====================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);

        JLabel title = new JLabel("Goals & Milestones");
        title.setForeground(TEXT);
        title.setFont(Theme.font(Font.BOLD, 25));

        JLabel subtitle = new JLabel(
                "Set goals, track milestones and monitor your progress."
        );
        subtitle.setForeground(MUTED);
        subtitle.setFont(Theme.font(Font.PLAIN, 13));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setBackground(BACKGROUND);
        titlePanel.add(title);
        titlePanel.add(subtitle);

        JButton addGoalButton = createButton("+ Add Goal");
        addGoalButton.addActionListener(e -> showGoalDialog(null));

        header.add(titlePanel, BorderLayout.WEST);
        header.add(addGoalButton, BorderLayout.EAST);

        return header;
    }

    // ==================== MAIN CONTENT ====================

    private JPanel createMainContent() {

        JPanel main = new JPanel(new GridLayout(1, 2, 15, 0));
        main.setBackground(BACKGROUND);

        main.add(createGoalSection());
        main.add(createMilestoneSection());

        return main;
    }

    private JPanel createGoalSection() {

        JPanel panel = createSectionPanel("Your Goals");

        String[] columns = {
                "ID", "Title", "Category", "Priority",
                "Start Date", "Target Date", "Status", "Progress"
        };

        goalModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        goalTable = createTable(goalModel);

        goalTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                refreshMilestones();
            }
        });

        JScrollPane scrollPane = new JScrollPane(goalTable);
        styleScrollPane(scrollPane);

        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        buttons.setBackground(PANEL);

        JButton editButton = createButton("Edit");
        JButton deleteButton = createButton("Delete");

        editButton.addActionListener(e -> editSelectedGoal());
        deleteButton.addActionListener(e -> deleteSelectedGoal());

        buttons.add(editButton);
        buttons.add(deleteButton);

        panel.add(buttons, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createMilestoneSection() {

        JPanel panel = createSectionPanel("Milestones");

        milestoneModel = new DefaultTableModel(
                new String[]{"ID", "Title", "Deadline", "Completed"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        milestoneTable = createTable(milestoneModel);

        JScrollPane scrollPane = new JScrollPane(milestoneTable);
        styleScrollPane(scrollPane);

        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(PANEL);

        progressLabel = new JLabel("Select a goal to view progress.");
        progressLabel.setForeground(ACCENT);
        progressLabel.setBorder(new EmptyBorder(8, 8, 8, 8));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        buttons.setBackground(PANEL);

        JButton addButton = createButton("+ Add");
        JButton editButton = createButton("Edit");
        JButton completeButton = createButton("Toggle Complete");
        JButton deleteButton = createButton("Delete");

        addButton.addActionListener(e -> showMilestoneDialog(null));
        editButton.addActionListener(e -> editSelectedMilestone());
        completeButton.addActionListener(e -> toggleSelectedMilestone());
        deleteButton.addActionListener(e -> deleteSelectedMilestone());

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(completeButton);
        buttons.add(deleteButton);

        bottom.add(progressLabel, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);

        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createBottomPanel() {

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.setBackground(BACKGROUND);

        JButton refreshButton = createButton("Refresh");
        refreshButton.addActionListener(e -> refreshGoals());

        panel.add(refreshButton);

        return panel;
    }

    // ==================== GOAL OPERATIONS ====================

    private void showGoalDialog(Goal existing) {

        JTextField titleField = new JTextField();
        JTextField descriptionField = new JTextField();
        JTextField categoryField = new JTextField();
        DatePickerField startDateField = new DatePickerField(
                LocalDate.now().toString()
        );
        DatePickerField targetDateField = new DatePickerField();

        JComboBox<Goal.Priority> priorityBox =
                new JComboBox<>(Goal.Priority.values());

        JComboBox<Goal.Status> statusBox =
                new JComboBox<>(Goal.Status.values());

        if (existing != null) {
            titleField.setText(existing.getTitle());
            descriptionField.setText(existing.getDescription());
            categoryField.setText(existing.getCategory());
            startDateField.setText(existing.getStartDate().toString());

            targetDateField.setText(
                    existing.getTargetDate() == null
                            ? ""
                            : existing.getTargetDate().toString()
            );

            priorityBox.setSelectedItem(existing.getPriority());
            statusBox.setSelectedItem(existing.getStatus());
        }

        JPanel form = createFormPanel();

        addFormField(form, "Title:", titleField);
        addFormField(form, "Description:", descriptionField);
        addFormField(form, "Category:", categoryField);
        addFormField(form, "Priority:", priorityBox);
        addFormField(form, "Start Date:", startDateField);
        addFormField(form, "Target Date:", targetDateField);

        if (existing != null) {
            addFormField(form, "Status:", statusBox);
        }

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                existing == null ? "Add Goal" : "Edit Goal",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String title = titleField.getText().trim();

            if (title.isEmpty()) {
                throw new IllegalArgumentException(
                        "Goal title is required."
                );
            }

            LocalDate startDate = LocalDate.parse(
                    startDateField.getText().trim()
            );

            String targetText = targetDateField.getText().trim();

            LocalDate targetDate = targetText.isEmpty()
                    ? null
                    : LocalDate.parse(targetText);

            Goal goal = new Goal(
                    title,
                    descriptionField.getText().trim(),
                    categoryField.getText().trim(),
                    (Goal.Priority) priorityBox.getSelectedItem(),
                    startDate,
                    targetDate
            );

            if (existing == null) {
                service.addGoal(goal);
            } else {
                goal.setId(existing.getId());
                goal.setStatus(
                        (Goal.Status) statusBox.getSelectedItem()
                );

                service.updateGoal(goal);
            }

            refreshGoals();

            JOptionPane.showMessageDialog(
                    this,
                    existing == null
                            ? "Goal added successfully!"
                            : "Goal updated successfully!"
            );

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void editSelectedGoal() {

        int row = goalTable.getSelectedRow();

        if (row == -1) {
            showMessage("Please select a goal first.");
            return;
        }

        try {
            int id = (int) goalModel.getValueAt(row, 0);
            Goal goal = service.getGoalById(id);

            showGoalDialog(goal);

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteSelectedGoal() {

        int row = goalTable.getSelectedRow();

        if (row == -1) {
            showMessage("Please select a goal first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete this goal and its milestones?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int id = (int) goalModel.getValueAt(row, 0);

            service.deleteGoal(id);

            refreshGoals();

            JOptionPane.showMessageDialog(
                    this,
                    "Goal deleted successfully!"
            );

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // ==================== MILESTONE OPERATIONS ====================

    private void showMilestoneDialog(Milestone existing) {

        int goalId = getSelectedGoalId();

        if (goalId == -1) {
            showMessage("Please select a goal first.");
            return;
        }

        JTextField titleField = new JTextField();

        DatePickerField deadlineField = new DatePickerField();

        if (existing != null) {
            titleField.setText(existing.getTitle());

            deadlineField.setText(
                    existing.getDeadline() == null
                            ? ""
                            : existing.getDeadline().toString()
            );
        }

        JPanel form = createFormPanel();

        addFormField(form, "Milestone Title:", titleField);
        addFormField(form, "Deadline:", deadlineField);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                existing == null ? "Add Milestone" : "Edit Milestone",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String title = titleField.getText().trim();

            if (title.isEmpty()) {
                throw new IllegalArgumentException(
                        "Milestone title is required."
                );
            }

            String deadlineText = deadlineField.getText().trim();

            LocalDate deadline = deadlineText.isEmpty()
                    ? null
                    : LocalDate.parse(deadlineText);

            int sortOrder = existing == null
                    ? service.getMilestones(goalId).size()
                    : existing.getSortOrder();

            Milestone milestone = new Milestone(
                    goalId,
                    title,
                    deadline,
                    sortOrder
            );

            if (existing == null) {
                service.addMilestone(milestone);
            } else {
                milestone.setId(existing.getId());
                milestone.setCompleted(existing.isCompleted());
                milestone.setCompletedAt(existing.getCompletedAt());

                service.updateMilestone(milestone);
            }

            refreshMilestones();

            JOptionPane.showMessageDialog(
                    this,
                    existing == null
                            ? "Milestone added successfully!"
                            : "Milestone updated successfully!"
            );

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void editSelectedMilestone() {

        int row = milestoneTable.getSelectedRow();

        if (row == -1) {
            showMessage("Please select a milestone first.");
            return;
        }

        try {
            int id = (int) milestoneModel.getValueAt(row, 0);

            int goalId = getSelectedGoalId();

            List<Milestone> milestones =
                    service.getMilestones(goalId);

            for (Milestone milestone : milestones) {
                if (milestone.getId() == id) {
                    showMilestoneDialog(milestone);
                    return;
                }
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void toggleSelectedMilestone() {

        int row = milestoneTable.getSelectedRow();

        if (row == -1) {
            showMessage("Please select a milestone first.");
            return;
        }

        try {
            int id = (int) milestoneModel.getValueAt(row, 0);

            boolean completed = "Yes".equals(
                    milestoneModel.getValueAt(row, 3)
            );

            service.completeMilestone(id, !completed);

            refreshMilestones();

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void deleteSelectedMilestone() {

        int row = milestoneTable.getSelectedRow();

        if (row == -1) {
            showMessage("Please select a milestone first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete this milestone?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int id = (int) milestoneModel.getValueAt(row, 0);

            service.deleteMilestone(id);

            refreshMilestones();

            JOptionPane.showMessageDialog(
                    this,
                    "Milestone deleted successfully!"
            );

        } catch (Exception ex) {
            showError(ex);
        }
    }

    // ==================== REFRESH ====================

    public void refreshGoals() {

        int selectedGoalId = getSelectedGoalId();

        goalModel.setRowCount(0);
        milestoneModel.setRowCount(0);

        progressLabel.setText("Select a goal to view progress.");

        try {

            List<Goal> goals = service.getAllGoals();

            int selectedRow = -1;

            for (Goal goal : goals) {

                int progress = service.getGoalProgress(goal.getId());

                goalModel.addRow(new Object[]{
                        goal.getId(),
                        goal.getTitle(),
                        goal.getCategory(),
                        goal.getPriority(),
                        goal.getStartDate(),
                        goal.getTargetDate() == null
                                ? "-"
                                : goal.getTargetDate(),
                        goal.getStatus(),
                        progress + "%"
                });

                if (goal.getId() == selectedGoalId) {
                    selectedRow = goalModel.getRowCount() - 1;
                }
            }

            if (selectedRow >= 0) {
                goalTable.setRowSelectionInterval(
                        selectedRow, selectedRow
                );
            } else if (goalModel.getRowCount() > 0) {
                goalTable.setRowSelectionInterval(0, 0);
            }

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private void refreshMilestones() {

        milestoneModel.setRowCount(0);

        int goalId = getSelectedGoalId();

        if (goalId == -1) {
            progressLabel.setText("Select a goal to view progress.");
            return;
        }

        try {

            List<Milestone> milestones =
                    service.getMilestones(goalId);

            for (Milestone milestone : milestones) {

                milestoneModel.addRow(new Object[]{
                        milestone.getId(),
                        milestone.getTitle(),
                        milestone.getDeadline() == null
                                ? "-"
                                : milestone.getDeadline(),
                        milestone.isCompleted() ? "Yes" : "No"
                });
            }

            int progress = service.getGoalProgress(goalId);

            progressLabel.setText(
                    "Progress: " + progress + "% ("
                            + milestones.stream()
                            .filter(Milestone::isCompleted)
                            .count()
                            + "/" + milestones.size()
                            + " milestones completed)"
            );

        } catch (Exception ex) {
            showError(ex);
        }
    }

    private int getSelectedGoalId() {

        if (goalTable == null || goalTable.getSelectedRow() == -1) {
            return -1;
        }

        int row = goalTable.getSelectedRow();

        return (int) goalModel.getValueAt(row, 0);
    }

    // ==================== UI HELPERS ====================

    private JPanel createSectionPanel(String title) {

        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBackground(PANEL);
        panel.setBorder(
                new EmptyBorder(12, 12, 12, 12)
        );

        JLabel heading = new JLabel(title);
        heading.setForeground(ACCENT);
        heading.setFont(
                Theme.font(Font.BOLD, 16)
        );

        panel.add(heading, BorderLayout.NORTH);

        return panel;
    }

    private JTable createTable(DefaultTableModel model) {

        JTable table = new HoverTable(model);

        table.setBackground(PANEL);
        table.setForeground(TEXT);
        table.setGridColor(Theme.BORDER);
        table.setSelectionBackground(
                Theme.SELECTION
        );
        table.setSelectionForeground(Theme.TEXT);
        table.setRowHeight(30);
        table.setFont(
                Theme.font(Font.PLAIN, 12)
        );
        table.setFillsViewportHeight(true);

        table.getTableHeader().setBackground(
                Theme.SURFACE_ALT
        );
        table.getTableHeader().setForeground(ACCENT);
        table.getTableHeader().setFont(
                Theme.font(Font.BOLD, 12)
        );

        return table;
    }

    private void styleScrollPane(JScrollPane scrollPane) {

        scrollPane.setBorder(
                BorderFactory.createEmptyBorder()
        );

        scrollPane.getViewport().setBackground(PANEL);
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(
                Theme.SURFACE_ALT
        );
        button.setForeground(ACCENT);
        button.setFocusPainted(false);
        button.setBorder(
                new EmptyBorder(8, 12, 8, 12)
        );
        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private JPanel createFormPanel() {

     JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));

        panel.setPreferredSize(new Dimension(420, 300));

        return panel;
    }

    private void addFormField(
            JPanel panel, String label, JComponent component) {

        panel.add(new JLabel(label));
        panel.add(component);
    }

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(this, message);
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
