package com.lifesync.gui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;

/** Small shared helpers for the date and time pickers. */
final class PickerUi {

    private PickerUi() {}

    static JButton iconButton(Icon icon) {
        JButton b = new JButton(icon);
        b.putClientProperty("JButton.buttonType", "toolBarButton");
        b.setFocusable(false);
        b.setMargin(new Insets(2, 6, 2, 6));
        b.setPreferredSize(new Dimension(32, 30));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JButton textButton(String text, Color fg) {
        JButton b = new JButton(text);
        b.putClientProperty("JButton.buttonType", "borderless");
        b.setForeground(fg);
        b.setFont(Theme.font(Font.BOLD, 12));
        b.setFocusable(false);
        b.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JButton cellButton(String text, boolean selected) {
        JButton b = new JButton(text);
        b.putClientProperty("JButton.buttonType", selected ? null : "borderless");
        b.setFont(Theme.font(selected ? Font.BOLD : Font.PLAIN, 12));
        b.setBackground(selected ? Theme.ACCENT : Theme.SURFACE);
        b.setForeground(selected ? Theme.ON_ACCENT : Theme.TEXT);
        b.setFocusable(false);
        b.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
