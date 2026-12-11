package com.lifesync;

import com.lifesync.database.DatabaseInitializer;
import com.lifesync.gui.MainFrame;
import com.lifesync.gui.Theme;
import com.lifesync.service.SettingsService;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        Theme.install();

        try {
            DatabaseInitializer.initialize();
        } catch (Exception e) {
            e.printStackTrace();
            javax.swing.JOptionPane.showMessageDialog(
                    null,
                    "LifeSync database could not be initialized.\\n" + e.getMessage(),
                    "Startup Error",
                    javax.swing.JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        boolean dark = false;
        try {
            dark = "Dark".equalsIgnoreCase(new SettingsService().getTheme());
        } catch (Exception e) {
            System.err.println("Could not load theme setting: " + e.getMessage());
        }
        final boolean useDark = dark;

        SwingUtilities.invokeLater(() -> {
            Theme.install(useDark);
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
