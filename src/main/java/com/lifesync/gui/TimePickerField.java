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
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

/**
 * A time input you pick from hour / minute / AM-PM columns instead of typing.
 * getText() / setText() still use HH:mm (24-hour), so existing parsing code keeps working.
 */
public class TimePickerField extends JPanel {

    private static final DateTimeFormatter SHOW =
            DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter ISO =
            DateTimeFormatter.ofPattern("HH:mm");

    private final JTextField field = new JTextField();
    private final JPopupMenu popup = new JPopupMenu();
    private LocalTime time;
    private Runnable onChange = () -> {};

    public TimePickerField() {
        this("");
    }

    public TimePickerField(String text) {
        super(new BorderLayout(4, 0));
        setOpaque(false);

        field.setEditable(false);
        field.setBackground(UIManager.getColor("TextField.background"));
        field.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        field.setToolTipText("Click to pick a time");

        JButton iconButton = PickerUi.iconButton(new ClockIcon());
        iconButton.setToolTipText("Pick a time");

        add(field, BorderLayout.CENTER);
        add(iconButton, BorderLayout.EAST);

        field.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (isEnabled()) openPopup();
            }
        });
        iconButton.addActionListener(e -> openPopup());

        setText(text);
    }

    // ---------- Public API ----------

    public String getText() {
        return time == null ? "" : time.format(ISO);
    }

    public void setText(String text) {
        setTime(parse(text));
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime value) {
        time = value == null ? null : value.withSecond(0).withNano(0);
        field.setText(time == null ? "" : time.format(SHOW));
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

    private static LocalTime parse(String text) {
        if (text == null || text.isBlank()) return null;
        String t = text.trim();
        try {
            return LocalTime.parse(t);
        } catch (Exception e) {
            try {
                return LocalTime.parse(t.toUpperCase(Locale.ENGLISH), SHOW);
            } catch (Exception ignored) {
                return null;
            }
        }
    }

    // ---------- Popup: hour | minute | AM/PM ----------

    private void openPopup() {
        popup.removeAll();
        popup.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        LocalTime base = time != null ? time : LocalTime.now();
        int hour12 = base.getHour() % 12 == 0 ? 12 : base.getHour() % 12;
        boolean pm = base.getHour() >= 12;

        String[] hours = new String[12];
        for (int i = 0; i < 12; i++) hours[i] = String.format("%02d", i + 1);
        String[] minutes = new String[60];
        for (int i = 0; i < 60; i++) minutes[i] = String.format("%02d", i);

        JList<String> hourList = column(hours);
        JList<String> minuteList = column(minutes);
        JList<String> ampmList = column(new String[] {"AM", "PM"});

        hourList.setSelectedIndex(hour12 - 1);
        minuteList.setSelectedIndex(base.getMinute());
        ampmList.setSelectedIndex(pm ? 1 : 0);

        Runnable commit = () -> {
            int h = hourList.getSelectedIndex() + 1;
            int m = minuteList.getSelectedIndex();
            boolean isPm = ampmList.getSelectedIndex() == 1;
            int h24 = (h % 12) + (isPm ? 12 : 0);
            setTime(LocalTime.of(h24, Math.max(0, m)));
        };
        hourList.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) commit.run(); });
        minuteList.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) commit.run(); });
        ampmList.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) commit.run(); });

        JPanel columns = new JPanel(new GridLayout(1, 3, 6, 0));
        columns.setOpaque(false);
        columns.add(scroll(hourList, "Hour"));
        columns.add(scroll(minuteList, "Min"));
        columns.add(scroll(ampmList, ""));

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        footer.setOpaque(false);
        JButton clear = PickerUi.textButton("Clear", Theme.MUTED);
        JButton now = PickerUi.textButton("Now", Theme.MUTED);
        JButton done = PickerUi.textButton("Done", Theme.ACCENT);
        clear.addActionListener(e -> { setTime(null); popup.setVisible(false); });
        now.addActionListener(e -> { setTime(LocalTime.now()); popup.setVisible(false); });
        done.addActionListener(e -> { commit.run(); popup.setVisible(false); });
        footer.add(clear);
        footer.add(now);
        footer.add(done);

        JPanel root = new JPanel(new BorderLayout(0, 8));
        root.setBackground(Theme.SURFACE);
        root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        root.add(columns, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        root.setPreferredSize(new Dimension(240, 250));

        popup.add(root);
        popup.show(this, 0, getHeight() + 2);

        hourList.ensureIndexIsVisible(hourList.getSelectedIndex());
        minuteList.ensureIndexIsVisible(minuteList.getSelectedIndex());
    }

    private static JList<String> column(String[] values) {
        JList<String> list = new JList<>(values);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setBackground(Theme.SURFACE);
        list.setForeground(Theme.TEXT);
        list.setSelectionBackground(Theme.ACCENT);
        list.setSelectionForeground(Theme.ON_ACCENT);
        list.setFixedCellHeight(28);
        list.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        DefaultListCellRenderer r = new DefaultListCellRenderer();
        r.setHorizontalAlignment(SwingConstants.CENTER);
        list.setCellRenderer(r);
        list.setFont(Theme.font(Font.PLAIN, 13));
        return list;
    }

    private static JPanel scroll(JList<String> list, String label) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label.isEmpty() ? " " : label, SwingConstants.CENTER);
        l.setFont(Theme.font(Font.PLAIN, 11));
        l.setForeground(Theme.MUTED);
        JScrollPane sp = new JScrollPane(list);
        sp.setBorder(RoundedBorder.of(Theme.BORDER));
        p.add(l, BorderLayout.NORTH);
        p.add(sp, BorderLayout.CENTER);
        return p;
    }

    // ---------- Icon ----------

    static final class ClockIcon implements Icon {
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(c.isEnabled() ? Theme.MUTED : Theme.BORDER);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawOval(x + 1, y + 1, 14, 14);
            g2.drawLine(x + 8, y + 4, x + 8, y + 8);
            g2.drawLine(x + 8, y + 8, x + 11, y + 10);
            g2.dispose();
        }

        @Override public int getIconWidth() { return 17; }
        @Override public int getIconHeight() { return 17; }
    }
}
