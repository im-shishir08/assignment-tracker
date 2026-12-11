package com.lifesync.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PlaceholderPanel extends JPanel {
    public PlaceholderPanel(String moduleName) {
        setLayout(new GridBagLayout());
        setBackground(Theme.BG);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(moduleName);
        title.setFont(Theme.font(Font.BOLD, 30));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("This module will be implemented in a later development phase.");
        subtitle.setForeground(Theme.MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        content.add(title);
        content.add(Box.createVerticalStrut(12));
        content.add(subtitle);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(content);
    }
}
