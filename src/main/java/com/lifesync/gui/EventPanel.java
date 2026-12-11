
package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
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

import com.lifesync.model.Event;
import com.lifesync.service.EventService;

public class EventPanel extends JPanel {

    private final Color BACKGROUND = Theme.BG;
    private final Color PANEL = Theme.SURFACE;
    private final Color ACCENT = Theme.ACCENT;
    private final Color TEXT = Theme.TEXT;
    private final Color MUTED = Theme.MUTED;

    private final EventService service = new EventService();

    private JTable eventTable;
    private DefaultTableModel tableModel;

    public EventPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        refreshEvents();
    }

    // ==================== HEADER ====================

    private JPanel createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BACKGROUND);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setBackground(BACKGROUND);

        JLabel title = new JLabel("Events");
        title.setForeground(TEXT);
        title.setFont(Theme.font(Font.BOLD, 25));

        JLabel subtitle = new JLabel(
                "Keep track of birthdays, exams, meetings and important events."
        );

        subtitle.setForeground(MUTED);
        subtitle.setFont(Theme.font(Font.PLAIN, 13));

        titlePanel.add(title);
        titlePanel.add(subtitle);

        JButton addButton = createButton("+ Add Event");
        addButton.addActionListener(e -> showEventDialog(null));

        header.add(titlePanel, BorderLayout.WEST);
        header.add(addButton, BorderLayout.EAST);

        return header;
    }

    // ==================== MAIN PANEL ====================

    private JPanel createMainPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(PANEL);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel heading = new JLabel("All Events");
        heading.setForeground(ACCENT);
        heading.setFont(Theme.font(Font.BOLD, 16));

        panel.add(heading, BorderLayout.NORTH);

        String[] columns = {
                "ID", "Title", "Category",
                "Date", "Time", "Description"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        eventTable = new HoverTable(tableModel);

        styleTable();

        JScrollPane scrollPane = new JScrollPane(eventTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(PANEL);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // ==================== BOTTOM PANEL ====================

    private JPanel createBottomPanel() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );

        panel.setBackground(BACKGROUND);

        JButton editButton = createButton("Edit");
        JButton deleteButton = createButton("Delete");
        JButton refreshButton = createButton("Refresh");

        editButton.addActionListener(e -> editSelectedEvent());
        deleteButton.addActionListener(e -> deleteSelectedEvent());
        refreshButton.addActionListener(e -> refreshEvents());

        panel.add(editButton);
        panel.add(deleteButton);
        panel.add(refreshButton);

        return panel;
    }

    // ==================== ADD / EDIT EVENT ====================

    private void showEventDialog(Event existing) {

        JTextField titleField = new JTextField();

        JTextField descriptionField = new JTextField();

        DatePickerField dateField = new DatePickerField(
                LocalDate.now().toString()
        );

        TimePickerField timeField = new TimePickerField();

        String[] categories = {
                "Birthday",
                "Exam",
                "Meeting",
                "Appointment",
                "Personal",
                "Holiday",
                "Other"
        };

        JComboBox<String> categoryBox =
                new JComboBox<>(categories);

        categoryBox.setEditable(true);

        if (existing != null) {

            titleField.setText(existing.getTitle());

            descriptionField.setText(
                    existing.getDescription() == null
                            ? ""
                            : existing.getDescription()
            );

            dateField.setText(existing.getEventDate().toString());

            timeField.setText(
                    existing.getEventTime() == null
                            ? ""
                            : existing.getEventTime().toString()
            );

            categoryBox.setSelectedItem(existing.getCategory());
        }

        JPanel form = new JPanel(
                new GridLayout(0, 2, 10, 12)
        );

        form.setPreferredSize(new Dimension(420, 280));

        addFormField(form, "Event Title:", titleField);
        addFormField(form, "Description:", descriptionField);
        addFormField(form, "Category:", categoryBox);
        addFormField(form, "Date:", dateField);
        addFormField(form, "Time:", timeField);

        JLabel hint = new JLabel("Time is optional.");
        hint.setForeground(MUTED);

        form.add(new JLabel(""));
        form.add(hint);

        int result = JOptionPane.showConfirmDialog(
                this,
                form,
                existing == null ? "Add Event" : "Edit Event",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {

            String title = titleField.getText().trim();

            String category = String.valueOf(
                    categoryBox.getSelectedItem()
            ).trim();

            if (title.isEmpty()) {
                throw new IllegalArgumentException(
                        "Event title is required."
                );
            }

            if (category.isEmpty()) {
                throw new IllegalArgumentException(
                        "Event category is required."
                );
            }

            LocalDate eventDate = LocalDate.parse(
                    dateField.getText().trim()
            );

            String timeText = timeField.getText().trim();

            LocalTime eventTime = timeText.isEmpty()
                    ? null
                    : LocalTime.parse(timeText);

            Event event = new Event(
                    title,
                    descriptionField.getText().trim(),
                    eventDate,
                    eventTime,
                    category
            );

            if (existing == null) {

                service.addEvent(event);

            } else {

                event.setId(existing.getId());
                service.updateEvent(event);
            }

            refreshEvents();

            JOptionPane.showMessageDialog(
                    this,
                    existing == null
                            ? "Event added successfully!"
                            : "Event updated successfully!"
            );

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // ==================== EDIT EVENT ====================

    private void editSelectedEvent() {

        int row = eventTable.getSelectedRow();

        if (row == -1) {
            showMessage("Please select an event first.");
            return;
        }

        try {

            int id = (int) tableModel.getValueAt(row, 0);

            Event event = service.getEventById(id);

            showEventDialog(event);

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // ==================== DELETE EVENT ====================

    private void deleteSelectedEvent() {

        int row = eventTable.getSelectedRow();

        if (row == -1) {
            showMessage("Please select an event first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this event?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            int id = (int) tableModel.getValueAt(row, 0);

            service.deleteEvent(id);

            refreshEvents();

            JOptionPane.showMessageDialog(
                    this,
                    "Event deleted successfully!"
            );

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // ==================== REFRESH EVENTS ====================

    public void refreshEvents() {

        if (tableModel == null) {
            return;
        }

        tableModel.setRowCount(0);

        try {

            List<Event> events = service.getAllEvents();

            for (Event event : events) {

                tableModel.addRow(new Object[]{
                        event.getId(),
                        event.getTitle(),
                        event.getCategory(),
                        event.getEventDate(),
                        event.getEventTime() == null
                                ? "-"
                                : event.getEventTime(),
                        event.getDescription()
                });
            }

        } catch (Exception ex) {

            showError(ex);
        }
    }

    // ==================== UI HELPERS ====================

    private void styleTable() {

        eventTable.setBackground(PANEL);
        eventTable.setForeground(TEXT);
        eventTable.setGridColor(Theme.BORDER);

        eventTable.setSelectionBackground(
                Theme.SELECTION
        );

        eventTable.setSelectionForeground(Theme.TEXT);

        eventTable.setRowHeight(32);

        eventTable.setFont(
                Theme.font(Font.PLAIN, 12)
        );

        eventTable.setFillsViewportHeight(true);

        eventTable.getTableHeader().setBackground(
                Theme.SURFACE_ALT
        );

        eventTable.getTableHeader().setForeground(ACCENT);

        eventTable.getTableHeader().setFont(
                Theme.font(Font.BOLD, 12)
        );
    }

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setBackground(Theme.SURFACE_ALT);
        button.setForeground(ACCENT);
        button.setFocusPainted(false);

        button.setBorder(
                new EmptyBorder(8, 14, 8, 14)
        );

        button.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    private void addFormField(
            JPanel panel,
            String label,
            JComponent component) {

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
