package com.lifesync.gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.time.temporal.WeekFields;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

/**
 * A date input you pick from a calendar instead of typing.
 * getText() / setText() still use yyyy-MM-dd, so existing parsing code keeps working.
 */
public class DatePickerField extends JPanel {

    private static final DateTimeFormatter SHOW =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final JTextField field = new JTextField();
    private final JPopupMenu popup = new JPopupMenu();
    private LocalDate date;
    private YearMonth shown = YearMonth.now();
    private Runnable onChange = () -> {};

    public DatePickerField() {
        this("");
    }

    public DatePickerField(String isoDate) {
        this(isoDate, 0);
    }

    /** columns kept for parity with JTextField(String, int). */
    public DatePickerField(String isoDate, int columns) {
        super(new BorderLayout(4, 0));
        setOpaque(false);

        if (columns > 0) field.setColumns(columns);
        field.setEditable(false);
        field.setBackground(UIManager.getColor("TextField.background"));
        field.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        field.setToolTipText("Click to pick a date");

        JButton iconButton = PickerUi.iconButton(new CalendarIcon());
        iconButton.setToolTipText("Pick a date");

        add(field, BorderLayout.CENTER);
        add(iconButton, BorderLayout.EAST);

        field.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isEnabled()) openPopup();
            }
        });
        iconButton.addActionListener(e -> openPopup());

        setText(isoDate);
    }

    // ---------- Public API (string-compatible with the old JTextField) ----------

    public String getText() {
        return date == null ? "" : date.toString();
    }

    public void setText(String text) {
        setDate(parse(text));
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate value) {
        date = value;
        field.setText(value == null ? "" : value.format(SHOW));
        onChange.run();
    }

    public JTextField getTextField() {
        return field;
    }

    void setOnChange(Runnable r) {
        onChange = r == null ? () -> {} : r;
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        field.setEnabled(enabled);
        for (Component c : getComponents()) c.setEnabled(enabled);
    }

    private static LocalDate parse(String text) {
        if (text == null || text.isBlank()) return null;
        String t = text.trim();
        try {
            return LocalDate.parse(t.length() >= 10 ? t.substring(0, 10) : t);
        } catch (Exception e) {
            try {
                return LocalDate.parse(t, SHOW);
            } catch (Exception ignored) {
                return null;
            }
        }
    }

    // ---------- Calendar popup ----------

    private void openPopup() {
        shown = YearMonth.from(date != null ? date : LocalDate.now());
        rebuildPopup();
        popup.show(this, 0, getHeight() + 2);
    }

    private void rebuildPopup() {
        popup.removeAll();
        popup.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBackground(Theme.SURFACE);
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header: ‹  December 2026  ›
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JButton prev = PickerUi.textButton("‹", Theme.MUTED);
        JButton next = PickerUi.textButton("›", Theme.MUTED);
        prev.setFont(Theme.font(Font.PLAIN, 18));
        next.setFont(Theme.font(Font.PLAIN, 18));
        prev.setToolTipText("Previous month");
        next.setToolTipText("Next month");
        prev.addActionListener(e -> { shown = shown.minusMonths(1); refresh(); });
        next.addActionListener(e -> { shown = shown.plusMonths(1); refresh(); });

        JLabel title = new JLabel(
                shown.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                        + " " + shown.getYear(),
                SwingConstants.CENTER);
        title.setFont(Theme.font(Font.BOLD, 14));
        title.setForeground(Theme.TEXT);

        header.add(prev, BorderLayout.WEST);
        header.add(title, BorderLayout.CENTER);
        header.add(next, BorderLayout.EAST);

        // Grid of days
        JPanel grid = new JPanel(new GridLayout(0, 7, 2, 2));
        grid.setOpaque(false);

        DayOfWeek first = WeekFields.of(Locale.getDefault()).getFirstDayOfWeek();
        for (int i = 0; i < 7; i++) {
            DayOfWeek d = first.plus(i);
            JLabel l = new JLabel(
                    d.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).substring(0, 2),
                    SwingConstants.CENTER);
            l.setFont(Theme.font(Font.PLAIN, 11));
            l.setForeground(Theme.MUTED);
            grid.add(l);
        }

        int offset = (shown.atDay(1).getDayOfWeek().getValue() - first.getValue() + 7) % 7;
        for (int i = 0; i < offset; i++) grid.add(new JLabel());

        LocalDate today = LocalDate.now();
        for (int day = 1; day <= shown.lengthOfMonth(); day++) {
            LocalDate d = shown.atDay(day);
            boolean selected = d.equals(date);
            boolean isToday = d.equals(today);

            JButton b = PickerUi.cellButton(String.valueOf(day), selected);
            if (!selected && isToday) {
                b.setForeground(Theme.ACCENT);
                b.setFont(Theme.font(Font.BOLD, 12));
            }
            b.addActionListener(e -> { setDate(d); popup.setVisible(false); });
            grid.add(b);
        }

        // Footer: Today · Clear
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        footer.setOpaque(false);

        JButton clear = PickerUi.textButton("Clear", Theme.MUTED);
        JButton todayBtn = PickerUi.textButton("Today", Theme.ACCENT);
        clear.addActionListener(e -> { setDate(null); popup.setVisible(false); });
        todayBtn.addActionListener(e -> { setDate(LocalDate.now()); popup.setVisible(false); });
        footer.add(clear);
        footer.add(todayBtn);

        root.add(header, BorderLayout.NORTH);
        root.add(grid, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        root.setPreferredSize(new Dimension(260, 268));

        popup.add(root);
    }

    private void refresh() {
        rebuildPopup();
        popup.pack();
        popup.revalidate();
        popup.repaint();
    }

    // ---------- Icon ----------

    static final class CalendarIcon implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.isEnabled() ? Theme.MUTED : Theme.BORDER);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(x + 1, y + 3, 14, 12, 3, 3);
            g2.drawLine(x + 1, y + 7, x + 15, y + 7);
            g2.drawLine(x + 5, y + 1, x + 5, y + 4);
            g2.drawLine(x + 11, y + 1, x + 11, y + 4);
            g2.dispose();
        }

        @Override public int getIconWidth() { return 17; }
        @Override public int getIconHeight() { return 17; }
    }
}
