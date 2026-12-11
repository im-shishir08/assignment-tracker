
package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.lifesync.model.Reminder;
import com.lifesync.repository.ReminderRepository;

public class MissedReminderReportPanel extends JPanel {

    private final ReminderRepository repository =
            new ReminderRepository();

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JLabel totalLabel =
            new JLabel("Total Missed: 0");

    private final DateTimeFormatter formatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public MissedReminderReportPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));

        JLabel heading = new JLabel("Missed Reminder Report");
        heading.setFont(Theme.font(Font.BOLD, 27));
        heading.setForeground(Theme.TEXT);

        JLabel subtitle = new JLabel(
                "Review reminders that were not delivered on time"
        );
        subtitle.setForeground(Theme.MUTED);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new javax.swing.BoxLayout(
                titlePanel, javax.swing.BoxLayout.Y_AXIS
        ));
        titlePanel.setOpaque(false);
        titlePanel.add(heading);
        titlePanel.add(javax.swing.Box.createVerticalStrut(7));
        titlePanel.add(subtitle);

        header.add(titlePanel, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        String[] columns = {
                "ID",
                "Title",
                "Scheduled Time",
                "Related Task",
                "Missed Since"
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
        table.getTableHeader().setFont(
                Theme.font(Font.BOLD, 12)
        );

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Theme.SURFACE);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        add(scrollPane, BorderLayout.CENTER);

        JPanel bottom = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 15, 8)
        );
        bottom.setOpaque(false);

        totalLabel.setForeground(Theme.DANGER);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFocusPainted(false);
        refreshButton.setBackground(Theme.SURFACE_ALT);
        refreshButton.setForeground(Theme.TEXT);

        refreshButton.addActionListener(e -> refreshReport());

        bottom.add(totalLabel);
        bottom.add(refreshButton);

        add(bottom, BorderLayout.SOUTH);

        refreshReport();
    }

    public void refreshReport() {

        try {

            List<Reminder> reminders = repository.findAll();

            tableModel.setRowCount(0);

            int missedCount = 0;
            LocalDateTime now = LocalDateTime.now();

            for (Reminder reminder : reminders) {

                if (reminder.getStatus() != Reminder.Status.MISSED) {
                    continue;
                }

                missedCount++;

                Duration duration = Duration.between(
                        reminder.getRemindAt(), now
                );

                long totalMinutes = Math.max(
                        0, duration.toMinutes()
                );

                long days = totalMinutes / 1440;
                long hours = (totalMinutes % 1440) / 60;
                long minutes = totalMinutes % 60;

                String missedSince;

                if (days > 0) {
                    missedSince = days + "d " + hours + "h";
                } else if (hours > 0) {
                    missedSince = hours + "h " + minutes + "m";
                } else {
                    missedSince = minutes + "m";
                }

                tableModel.addRow(new Object[]{
                        reminder.getId(),
                        reminder.getTitle(),
                        reminder.getRemindAt().format(formatter),
                        reminder.getRelatedTaskId() == null
                                ? "-"
                                : reminder.getRelatedTaskId(),
                        missedSince
                });
            }

            totalLabel.setText("Total Missed: " + missedCount);

        } catch (Exception e) {

            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Report Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
