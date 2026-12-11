
package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;

import com.lifesync.model.AnalyticsData;
import com.lifesync.service.AnalyticsService;

public class ProductivityAnalyticsPanel extends JPanel {

    private final Color BACKGROUND = Theme.BG;
    private final Color PANEL = Theme.SURFACE;
    private final Color TEXT = Theme.TEXT;
    private final Color MUTED = Theme.MUTED;
    private final Color ACCENT = Theme.ACCENT;
    private final Color BLUE = Theme.INFO;
    private final Color ORANGE = Theme.WARNING;
    private final Color RED = Theme.DANGER;

    private final AnalyticsService analyticsService;

    private JComboBox<String> rangeCombo;
    private JLabel totalTasksValue;
    private JLabel completedTasksValue;
    private JLabel pendingTasksValue;
    private JLabel completionRateValue;
    private JLabel focusTimeValue;
    private JLabel focusSessionsValue;
    private JLabel habitValue;
    private JLabel missedRemindersValue;

    private DailyChartPanel chartPanel;

    public ProductivityAnalyticsPanel() {

        analyticsService = new AnalyticsService();

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        createHeader();
        createContent();

        refreshData();
    }

    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = new JLabel("Productivity Analytics");
        title.setFont(Theme.font(Font.BOLD, 25));
        title.setForeground(TEXT);

        JLabel subtitle = new JLabel(
                "Track your progress and understand your productivity"
        );
        subtitle.setFont(Theme.font(Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);

        rangeCombo = new JComboBox<>(new String[]{
                "Last 7 Days",
                "Last 30 Days",
                "All Time"
        });

        rangeCombo.setFont(Theme.font(Font.PLAIN, 13));
        rangeCombo.setBackground(PANEL);
        rangeCombo.setForeground(TEXT);
        rangeCombo.setFocusable(false);

        JButton refreshButton = createButton("Refresh");

        refreshButton.addActionListener(e -> refreshData());
        rangeCombo.addActionListener(e -> refreshData());

        controls.add(rangeCombo);
        controls.add(refreshButton);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(controls, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    private void createContent() {

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BACKGROUND);

        JPanel summaryGrid = new JPanel(new GridLayout(2, 3, 12, 12));
        summaryGrid.setOpaque(false);

        totalTasksValue = createValueLabel();
        completedTasksValue = createValueLabel();
        pendingTasksValue = createValueLabel();
        completionRateValue = createValueLabel();
        focusTimeValue = createValueLabel();
        missedRemindersValue = createValueLabel();

        summaryGrid.add(createCard(
                "Total Tasks", totalTasksValue, BLUE));

        summaryGrid.add(createCard(
                "Completed Tasks", completedTasksValue, ACCENT));

        summaryGrid.add(createCard(
                "Pending Tasks", pendingTasksValue, ORANGE));

        summaryGrid.add(createCard(
                "Completion Rate", completionRateValue, ACCENT));

        summaryGrid.add(createCard(
                "Total Focus Time", focusTimeValue, BLUE));

        summaryGrid.add(createCard(
                "Missed Reminders", missedRemindersValue, RED));

        summaryGrid.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 220));

        content.add(summaryGrid);
        content.add(Box.createVerticalStrut(18));

        chartPanel = new DailyChartPanel();
        chartPanel.setPreferredSize(new Dimension(700, 300));
        chartPanel.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 320));

        JPanel chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBackground(PANEL);
        chartContainer.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel chartTitle = new JLabel("Daily Task Productivity");
        chartTitle.setForeground(TEXT);
        chartTitle.setFont(Theme.font(Font.BOLD, 17));

        chartContainer.add(chartTitle, BorderLayout.NORTH);
        chartContainer.add(chartPanel, BorderLayout.CENTER);
        chartContainer.setPreferredSize(new Dimension(700, 340));
        chartContainer.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 360));

        content.add(chartContainer);
        content.add(Box.createVerticalStrut(18));

        JPanel detailsGrid = new JPanel(new GridLayout(1, 2, 12, 12));
        detailsGrid.setOpaque(false);
        detailsGrid.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 115));

        focusSessionsValue = createValueLabel();
        habitValue = createValueLabel();

        detailsGrid.add(createCard(
                "Focus Sessions", focusSessionsValue, BLUE));

        detailsGrid.add(createCard(
                "Active Habits / Completions", habitValue, ACCENT));

        content.add(detailsGrid);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(BACKGROUND);
        scrollPane.setBackground(BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createCard(
            String title,
            JLabel value,
            Color accent) {

        JPanel card = new JPanel(new BorderLayout(5, 10));
        card.setBackground(PANEL);
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(Font.PLAIN, 13));
        titleLabel.setForeground(MUTED);

        value.setForeground(accent);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    private JLabel createValueLabel() {

        JLabel label = new JLabel("0");
        label.setFont(Theme.font(Font.BOLD, 25));
        label.setForeground(TEXT);

        return label;
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(Theme.font(Font.BOLD, 12));
        button.setForeground(BACKGROUND);
        button.setBackground(ACCENT);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(9, 16, 9, 16));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        return button;
    }

    public void refreshData() {

        if (rangeCombo == null) {
            return;
        }

        String selectedRange =
                (String) rangeCombo.getSelectedItem();

        try {

            AnalyticsData data =
                    analyticsService.getAnalytics(selectedRange);

            updateDashboard(data);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load productivity analytics:\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );

            e.printStackTrace();
        }
    }

    private void updateDashboard(AnalyticsData data) {

        totalTasksValue.setText(
                String.valueOf(data.getTotalTasks()));

        completedTasksValue.setText(
                String.valueOf(data.getCompletedTasks()));

        pendingTasksValue.setText(
                String.valueOf(data.getPendingTasks()));

        completionRateValue.setText(
                String.format("%.1f%%", data.getCompletionRate()));

        focusTimeValue.setText(
                formatMinutes(data.getTotalFocusMinutes()));

        focusSessionsValue.setText(
                data.getTotalFocusSessions()
                        + " total / "
                        + data.getCompletedFocusSessions()
                        + " completed"
        );

        habitValue.setText(
                data.getActiveHabits()
                        + " active / "
                        + data.getHabitCompletions()
                        + " completions"
        );

        missedRemindersValue.setText(
                String.valueOf(data.getMissedReminders()));

        chartPanel.setStats(data.getDailyStats());
    }

    private String formatMinutes(int minutes) {

        int hours = minutes / 60;
        int remainingMinutes = minutes % 60;

        if (hours > 0) {
            return hours + "h " + remainingMinutes + "m";
        }

        return remainingMinutes + "m";
    }

    private class DailyChartPanel extends JPanel {

        private List<AnalyticsData.DailyStat> stats =
                List.of();

        private final DateTimeFormatter inputFormat =
                DateTimeFormatter.ISO_LOCAL_DATE;

        private final DateTimeFormatter labelFormat =
                DateTimeFormatter.ofPattern("dd MMM");

        DailyChartPanel() {
            setBackground(PANEL);
            setPreferredSize(new Dimension(600, 260));
        }

        void setStats(List<AnalyticsData.DailyStat> stats) {

            this.stats = stats == null ? List.of() : stats;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            int left = 45;
            int right = 20;
            int top = 25;
            int bottom = 45;

            int chartWidth = width - left - right;
            int chartHeight = height - top - bottom;

            if (chartWidth <= 0 || chartHeight <= 0) {
                g.dispose();
                return;
            }

            int maxValue = 1;

            for (AnalyticsData.DailyStat stat : stats) {
                maxValue = Math.max(maxValue, stat.getTotalTasks());
            }

            g.setFont(Theme.font(Font.PLAIN, 10));
            g.setColor(MUTED);

            for (int i = 0; i <= 4; i++) {

                int y = top + chartHeight
                        - (i * chartHeight / 4);

                int value = maxValue * i / 4;

                g.drawString(String.valueOf(value), 10, y + 4);

                g.setColor(Theme.BORDER);
                g.drawLine(left, y, width - right, y);
                g.setColor(MUTED);
            }

            if (stats.isEmpty()) {

                g.setColor(MUTED);
                g.setFont(Theme.font(Font.PLAIN, 14));

                String message = "No task data available for this period";
                FontMetrics metrics = g.getFontMetrics();

                g.drawString(
                        message,
                        (width - metrics.stringWidth(message)) / 2,
                        height / 2
                );

                g.dispose();
                return;
            }

            int count = stats.size();
            int slotWidth = Math.max(1, chartWidth / count);
            int barWidth = Math.max(5, Math.min(24, slotWidth / 3));

            for (int i = 0; i < count; i++) {

                AnalyticsData.DailyStat stat = stats.get(i);

                int x = left + i * slotWidth
                        + (slotWidth - barWidth) / 2;

                int totalHeight = stat.getTotalTasks()
                        * chartHeight / maxValue;

                int completedHeight = stat.getCompletedTasks()
                        * chartHeight / maxValue;

                int totalY = top + chartHeight - totalHeight;
                int completedY = top + chartHeight - completedHeight;

                g.setColor(BLUE);
                g.fillRoundRect(
                        x, totalY,
                        barWidth, Math.max(0, totalHeight),
                        7, 7
                );

                g.setColor(ACCENT);
                g.fillRoundRect(
                        x, completedY,
                        barWidth, Math.max(0, completedHeight),
                        7, 7
                );

                try {

                    LocalDate date = LocalDate.parse(
                            stat.getDate(), inputFormat);

                    String label = date.format(labelFormat);

                    g.setColor(MUTED);
                    g.setFont(Theme.font(Font.PLAIN, 9));

                    FontMetrics metrics = g.getFontMetrics();

                    g.drawString(
                            label,
                            x + (barWidth - metrics.stringWidth(label)) / 2,
                            height - 15
                    );

                } catch (Exception ignored) {
                    // Ignore invalid date labels.
                }
            }

            g.dispose();
        }
    }
}
