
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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.lifesync.model.FocusSession;
import com.lifesync.model.Task;
import com.lifesync.service.FocusService;

public class FocusModePanel extends JPanel {

    private final Color BACKGROUND = Theme.BG;
    private final Color PANEL = Theme.SURFACE;
    private final Color TEXT = Theme.TEXT;
    private final Color MUTED = Theme.MUTED;
    private final Color ACCENT = Theme.ACCENT;
    private final Color BLUE = Theme.INFO;
    private final Color RED = Theme.DANGER;

    private final FocusService focusService;

    private JComboBox<TaskOption> taskCombo;
    private JSpinner focusDurationSpinner;
    private JSpinner breakDurationSpinner;

    private JLabel timerLabel;
    private JLabel modeLabel;
    private JLabel statusLabel;

    private JButton startPauseButton;
    private JButton endButton;
    private JButton breakButton;

    private JTable historyTable;
    private DefaultTableModel historyModel;

    private Timer timer;

    private int remainingSeconds = 25 * 60;
    private int elapsedSeconds = 0;
    private int activeSessionId = -1;

    private boolean running = false;
    private boolean breakMode = false;

    public FocusModePanel() {

        focusService = new FocusService();

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        createHeader();
        createMainContent();
        createHistoryPanel();

        timer = new Timer(1000, e -> timerTick());

        refreshData();
        updateTimerDisplay();
        updateControls();
    }

    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);

        JLabel title = new JLabel("Focus Mode");
        title.setFont(Theme.font(Font.BOLD, 25));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Stay focused, work in sessions, and track your progress"
        );
        subtitle.setFont(Theme.font(Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JButton refreshButton = createButton("Refresh", BLUE);
        refreshButton.addActionListener(e -> refreshData());

        header.add(titlePanel, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void createMainContent() {

        JPanel main = new JPanel(new GridLayout(1, 2, 15, 0));
        main.setOpaque(false);

        main.add(createTimerPanel());
        main.add(createSettingsPanel());

        add(main, BorderLayout.CENTER);
    }

    private JPanel createTimerPanel() {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(PANEL);
        panel.setBorder(new EmptyBorder(25, 20, 25, 20));

        modeLabel = new JLabel("FOCUS SESSION");
        modeLabel.setFont(Theme.font(Font.BOLD, 14));
        modeLabel.setForeground(ACCENT);
        modeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        timerLabel = new JLabel("25:00");
        timerLabel.setFont(Theme.font(Font.BOLD, 66));
        timerLabel.setForeground(TEXT);
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel = new JLabel("Ready when you are");
        statusLabel.setFont(Theme.font(Font.PLAIN, 13));
        statusLabel.setForeground(MUTED);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        startPauseButton = createButton("Start Focus", ACCENT);
        startPauseButton.addActionListener(e -> toggleTimer());

        endButton = createButton("End Session", RED);
        endButton.addActionListener(e -> endCurrentSession());

        breakButton = createButton("Start Break", BLUE);
        breakButton.addActionListener(e -> startBreak());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        buttons.setOpaque(false);
        buttons.add(startPauseButton);
        buttons.add(endButton);

        panel.add(Box.createVerticalGlue());
        panel.add(modeLabel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(timerLabel);
        panel.add(Box.createVerticalStrut(12));
        panel.add(statusLabel);
        panel.add(Box.createVerticalStrut(25));
        panel.add(buttons);
        panel.add(Box.createVerticalStrut(12));
        panel.add(breakButton);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private JPanel createSettingsPanel() {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(PANEL);
        panel.setBorder(new EmptyBorder(22, 20, 22, 20));

        JLabel heading = new JLabel("Session Settings");
        heading.setFont(Theme.font(Font.BOLD, 18));
        heading.setForeground(TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel taskLabel = createFieldLabel("Link a task");

        taskCombo = new JComboBox<>();
        styleCombo(taskCombo);
        taskCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        taskCombo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel focusLabel = createFieldLabel("Focus duration (minutes)");

        focusDurationSpinner = new JSpinner(
                new SpinnerNumberModel(25, 1, 180, 1)
        );
        styleSpinner(focusDurationSpinner);

        JLabel breakLabel = createFieldLabel("Break duration (minutes)");

        breakDurationSpinner = new JSpinner(
                new SpinnerNumberModel(5, 1, 60, 1)
        );
        styleSpinner(breakDurationSpinner);

        JLabel guide = new JLabel(
                "<html><div style='width:230px'>"
                + "Choose a task, set your focus duration, and start. "
                + "Your focus sessions will be saved automatically."
                + "</div></html>"
        );
        guide.setForeground(MUTED);
        guide.setFont(Theme.font(Font.PLAIN, 12));

        panel.add(heading);
        panel.add(Box.createVerticalStrut(25));
        panel.add(taskLabel);
        panel.add(Box.createVerticalStrut(7));
        panel.add(taskCombo);
        panel.add(Box.createVerticalStrut(20));
        panel.add(focusLabel);
        panel.add(Box.createVerticalStrut(7));
        panel.add(focusDurationSpinner);
        panel.add(Box.createVerticalStrut(20));
        panel.add(breakLabel);
        panel.add(Box.createVerticalStrut(7));
        panel.add(breakDurationSpinner);
        panel.add(Box.createVerticalStrut(25));
        panel.add(guide);
        panel.add(Box.createVerticalGlue());

        return panel;
    }

    private void createHistoryPanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(PANEL);
        panel.setBorder(new EmptyBorder(16, 18, 16, 18));
        panel.setPreferredSize(new Dimension(700, 235));

        JLabel heading = new JLabel("Recent Focus Sessions");
        heading.setFont(Theme.font(Font.BOLD, 17));
        heading.setForeground(TEXT);

        historyModel = new DefaultTableModel(
                new Object[]{
                        "Task", "Started At", "Duration", "Result"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new HoverTable(historyModel);
        styleTable(historyTable);

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(PANEL);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        add(panel, BorderLayout.SOUTH);
    }

    private JLabel createFieldLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(Theme.font(Font.BOLD, 13));
        label.setForeground(MUTED);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        return label;
    }

    private JButton createButton(String text, Color background) {

        JButton button = new JButton(text);
        button.setFont(Theme.font(Font.BOLD, 12));
        button.setForeground(BACKGROUND);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 15, 10, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    private void styleCombo(JComboBox<?> combo) {

        combo.setFont(Theme.font(Font.PLAIN, 13));
        combo.setBackground(Theme.SURFACE_ALT);
        combo.setForeground(TEXT);
    }

    private void styleSpinner(JSpinner spinner) {

        spinner.setFont(Theme.font(Font.PLAIN, 13));
        spinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        spinner.setAlignmentX(Component.LEFT_ALIGNMENT);

        JComponent editor = spinner.getEditor();

        if (editor instanceof JSpinner.DefaultEditor defaultEditor) {

            defaultEditor.getTextField().setBackground(
                    Theme.SURFACE_ALT);

            defaultEditor.getTextField().setForeground(TEXT);
            defaultEditor.getTextField().setCaretColor(ACCENT);
        }
    }

    private void styleTable(JTable table) {

        table.setBackground(PANEL);
        table.setForeground(TEXT);
        table.setSelectionBackground(Theme.SELECTION);
        table.setSelectionForeground(TEXT);
        table.setGridColor(Theme.BORDER);
        table.setRowHeight(30);
        table.setFont(Theme.font(Font.PLAIN, 12));
        table.setFillsViewportHeight(true);

        table.getTableHeader().setBackground(
                Theme.SURFACE_ALT);

        table.getTableHeader().setForeground(TEXT);

        table.getTableHeader().setFont(
                Theme.font(Font.BOLD, 12));
    }

    private void toggleTimer() {

        if (running) {
            pauseTimer();
        } else {
            startTimer();
        }
    }

    private void startTimer() {

        if (running) {
            return;
        }

        if (remainingSeconds <= 0) {
            return;
        }

        if (!breakMode && activeSessionId == -1) {

            int focusMinutes =
                    (Integer) focusDurationSpinner.getValue();

            remainingSeconds = focusMinutes * 60;
            elapsedSeconds = 0;

            updateTimerDisplay();

            try {

                TaskOption selected =
                        (TaskOption) taskCombo.getSelectedItem();

                Integer taskId = selected == null
                        ? null : selected.id;

                activeSessionId =
                        focusService.startSession(taskId);

            } catch (SQLException e) {

                showDatabaseError(e);
                return;
            }
        }

        running = true;
        timer.start();

        statusLabel.setText(
                breakMode ? "Break in progress..." : "Stay focused..."
        );

        updateControls();
    }

    private void pauseTimer() {

        running = false;
        timer.stop();

        statusLabel.setText("Paused");
        updateControls();
    }

    private void timerTick() {

        if (!running || remainingSeconds <= 0) {
            return;
        }

        remainingSeconds--;

        if (!breakMode) {
            elapsedSeconds++;
        }

        updateTimerDisplay();

        if (remainingSeconds == 0) {

            timer.stop();
            running = false;

            if (breakMode) {

                breakMode = false;
                resetFocusTimer();

                statusLabel.setText("Break complete. Ready to focus!");

            } else {

                finishFocusSession(true);
                resetFocusTimer();

                statusLabel.setText("Focus session completed!");
            }

            updateControls();
        }
    }

    private void startBreak() {

        if (breakMode) {
            return;
        }

        if (activeSessionId != -1) {

            boolean saved = finishFocusSession(false);

            if (!saved) {
                return;
            }
        }

        timer.stop();
        running = false;
        breakMode = true;

        int breakMinutes =
                (Integer) breakDurationSpinner.getValue();

        remainingSeconds = breakMinutes * 60;
        elapsedSeconds = 0;

        modeLabel.setText("BREAK TIME");
        modeLabel.setForeground(BLUE);

        updateTimerDisplay();

        startTimer();
        updateControls();
    }

    private void endCurrentSession() {

        if (breakMode) {

            timer.stop();
            running = false;
            breakMode = false;

            resetFocusTimer();

            statusLabel.setText("Break ended.");

            updateControls();
            return;
        }

        if (activeSessionId != -1) {

            boolean saved = finishFocusSession(false);

            if (!saved) {
                return;
            }
        }

        timer.stop();
        running = false;

        resetFocusTimer();

        statusLabel.setText("Session ended.");

        updateControls();
    }

    private boolean finishFocusSession(boolean completed) {

        if (activeSessionId == -1) {
            return true;
        }

        timer.stop();
        running = false;

        int durationMinutes = elapsedSeconds / 60;

        if (elapsedSeconds > 0 && durationMinutes == 0) {
            durationMinutes = 1;
        }

        try {

            focusService.finishSession(
                    activeSessionId,
                    durationMinutes,
                    completed
            );

            activeSessionId = -1;
            elapsedSeconds = 0;

            refreshHistory();

            return true;

        } catch (SQLException e) {

            showDatabaseError(e);

            return false;
        }
    }

    private void resetFocusTimer() {

        int focusMinutes =
                (Integer) focusDurationSpinner.getValue();

        remainingSeconds = focusMinutes * 60;
        elapsedSeconds = 0;

        modeLabel.setText("FOCUS SESSION");
        modeLabel.setForeground(ACCENT);

        updateTimerDisplay();
    }

    private void updateTimerDisplay() {

        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;

        timerLabel.setText(
                String.format("%02d:%02d", minutes, seconds)
        );
    }

    private void updateControls() {

        if (startPauseButton == null) {
            return;
        }

        startPauseButton.setText(
                running ? "Pause" : "Start / Resume"
        );

        endButton.setEnabled(
                activeSessionId != -1 || breakMode
        );

        breakButton.setEnabled(!breakMode);

        taskCombo.setEnabled(
                activeSessionId == -1 && !running && !breakMode
        );

        focusDurationSpinner.setEnabled(
                activeSessionId == -1 && !breakMode
        );

        breakDurationSpinner.setEnabled(!breakMode);
    }

    public void refreshData() {

        if (taskCombo == null) {
            return;
        }

        if (activeSessionId != -1 || running || breakMode) {
            refreshHistory();
            return;
        }

        loadTasks();
        refreshHistory();
    }

    private void loadTasks() {

        try {

            TaskOption previous =
                    (TaskOption) taskCombo.getSelectedItem();

            Integer previousId =
                    previous == null ? null : previous.id;

            taskCombo.removeAllItems();

            taskCombo.addItem(
                    new TaskOption(null, "No task linked")
            );

            List<Task> tasks = focusService.getTasks();

            for (Task task : tasks) {

                if (task.getStatus() == Task.Status.COMPLETED
                        || task.getStatus() == Task.Status.CANCELLED) {
                    continue;
                }

                taskCombo.addItem(new TaskOption(
                        task.getId(),
                        task.getTitle()
                ));
            }

            if (previousId != null) {

                for (int i = 0; i < taskCombo.getItemCount(); i++) {

                    TaskOption option = taskCombo.getItemAt(i);

                    if (previousId.equals(option.id)) {
                        taskCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }

        } catch (SQLException e) {

            showDatabaseError(e);
        }
    }

    private void refreshHistory() {

        if (historyModel == null) {
            return;
        }

        historyModel.setRowCount(0);

        try {

            List<FocusSession> sessions =
                    focusService.getRecentSessions();

            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

            for (FocusSession session : sessions) {

                String startedAt = session.getStartedAt();

                try {

                    startedAt = LocalDateTime.parse(startedAt)
                            .format(formatter);

                } catch (Exception ignored) {
                    // Keep original database value.
                }

                String result;

                if (session.getEndedAt() == null) {
                    result = "Interrupted / Active";
                } else if (session.isCompleted()) {
                    result = "Completed";
                } else {
                    result = "Stopped";
                }

                historyModel.addRow(new Object[]{
                        session.getTaskTitle(),
                        startedAt,
                        session.getDurationMinutes() + " min",
                        result
                });
            }

        } catch (SQLException e) {

            showDatabaseError(e);
        }
    }

    private void showDatabaseError(SQLException e) {

        JOptionPane.showMessageDialog(
                this,
                "Could not complete the operation:\n" + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
        );

        e.printStackTrace();
    }

    private static class TaskOption {

        private final Integer id;
        private final String title;

        TaskOption(Integer id, String title) {
            this.id = id;
            this.title = title;
        }

        @Override
        public String toString() {
            return title;
        }
    }

    /** Stops background timers when the window is rebuilt (e.g. theme change). */
    public void stopTimers() {
        if (timer != null) {
            timer.stop();
        }
    }
}
