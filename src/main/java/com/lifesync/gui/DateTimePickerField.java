package com.lifesync.gui;

import java.awt.GridLayout;
import java.time.LocalTime;

import javax.swing.JPanel;

/**
 * Date picker + time picker side by side.
 * getText() / setText() use "yyyy-MM-dd HH:mm", matching the old text fields.
 */
public class DateTimePickerField extends JPanel {

    private final DatePickerField datePicker = new DatePickerField();
    private final TimePickerField timePicker = new TimePickerField();

    public DateTimePickerField() {
        this("");
    }

    public DateTimePickerField(String text) {
        super(new GridLayout(1, 2, 6, 0));
        setOpaque(false);
        add(datePicker);
        add(timePicker);

        // Picking a date with no time yet fills in a sensible time so the value is complete.
        datePicker.setOnChange(() -> {
            if (datePicker.getDate() != null && timePicker.getTime() == null) {
                timePicker.setTime(LocalTime.of(23, 59));
            }
        });

        setText(text);
    }

    public String getText() {
        String d = datePicker.getText();
        String t = timePicker.getText();
        if (d.isEmpty() && t.isEmpty()) return "";
        return (d + " " + t).trim();
    }

    public void setText(String text) {
        if (text == null || text.isBlank()) {
            datePicker.setDate(null);
            timePicker.setTime(null);
            return;
        }
        String[] parts = text.trim().split("[ T]", 2);
        timePicker.setText(parts.length > 1 ? parts[1] : "");
        datePicker.setText(parts[0]);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        datePicker.setEnabled(enabled);
        timePicker.setEnabled(enabled);
    }
}
