
package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

import com.lifesync.service.SettingsService;

public class MainFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private final JLabel clockLabel = new JLabel();
    private final JLabel greetingLabel = new JLabel();

    private final Map<String, JButton> navButtons =
            new LinkedHashMap<>();

    private final Map<String, String> pageNames =
            new LinkedHashMap<>();

    private final SettingsService settingsService =
            new SettingsService();

    private TaskManagerPanel taskManagerPanel;
    private DailyPlannerPanel dailyPlannerPanel;
    private RecurringTaskPanel recurringTaskPanel;
    private ReminderPanel reminderPanel;
    private MissedReminderReportPanel missedReminderReportPanel;
    private AssignmentPanel assignmentPanel;
    private HabitTrackerPanel habitTrackerPanel;
    private GoalMilestonePanel goalMilestonePanel;
    private EventPanel eventPanel;
    private NotesListPanel notesListPanel;
    private ExpenseTrackerPanel expenseTrackerPanel;
    private ProductivityAnalyticsPanel productivityAnalyticsPanel;
    private FocusModePanel focusModePanel;
    private SettingsPanel settingsPanel;
    private DashboardPanel dashboardPanel;

    private Timer clockTimer;

    private PageFlash pageFlash;

    public MainFrame() {
        this("Dashboard");
    }

    public MainFrame(String startPage) {

        setTitle("Assignment Tracker – Data management assistant");
        setIconImages(Theme.logoSizes());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 700));
        setSize(1380, 850);
        setLocationRelativeTo(null);

        String[] pages = {
            "Dashboard",
            "Daily Planner",
            "Task Manager",
            "Assignments",
            "Reminders",
            "Recurring Tasks",
            "Habit Tracker",
            "Goals & Milestones",
            "Events",
            "Notes & Lists",
            "Expense Tracker",
            "Productivity Analytics",
            "Missed Reminder Report",
            "Focus Mode",
            "Settings"
        };

        createPages(pages);

        setLayout(new BorderLayout());

        add(createSidebar(pages), BorderLayout.WEST);
        add(createMainArea(), BorderLayout.CENTER);

        refreshDisplayName();

        showPage(startPage);
    }

    // ==================== CREATE PAGES ====================

    private void createPages(String[] pages) {

        for (String page : pages) {

            String key = page.toUpperCase()
                    .replaceAll("[^A-Z]", "");

            pageNames.put(page, key);

            if (page.equals("Dashboard")) {

                dashboardPanel = new DashboardPanel();
                dashboardPanel.setNavigator(this::showPage);
                contentPanel.add(dashboardPanel, key);

            } else if (page.equals("Task Manager")) {

                taskManagerPanel = new TaskManagerPanel();
                contentPanel.add(taskManagerPanel, key);

            } else if (page.equals("Daily Planner")) {

                dailyPlannerPanel = new DailyPlannerPanel();
                contentPanel.add(dailyPlannerPanel, key);

            } else if (page.equals("Recurring Tasks")) {

                recurringTaskPanel = new RecurringTaskPanel();
                contentPanel.add(recurringTaskPanel, key);

            } else if (page.equals("Reminders")) {

                reminderPanel = new ReminderPanel();
                contentPanel.add(reminderPanel, key);

            } else if (page.equals("Missed Reminder Report")) {

                missedReminderReportPanel =
                        new MissedReminderReportPanel();

                contentPanel.add(missedReminderReportPanel, key);

            } else if (page.equals("Assignments")) {

                assignmentPanel = new AssignmentPanel();
                contentPanel.add(assignmentPanel, key);

            } else if (page.equals("Habit Tracker")) {

                habitTrackerPanel = new HabitTrackerPanel();
                contentPanel.add(habitTrackerPanel, key);

            } else if (page.equals("Goals & Milestones")) {

                goalMilestonePanel = new GoalMilestonePanel();
                contentPanel.add(goalMilestonePanel, key);

            } else if (page.equals("Events")) {

                eventPanel = new EventPanel();
                contentPanel.add(eventPanel, key);

            } else if (page.equals("Notes & Lists")) {

                notesListPanel = new NotesListPanel();
                contentPanel.add(notesListPanel, key);

            } else if (page.equals("Expense Tracker")) {

                expenseTrackerPanel = new ExpenseTrackerPanel();
                contentPanel.add(expenseTrackerPanel, key);

            } else if (page.equals("Productivity Analytics")) {

                productivityAnalyticsPanel =
                        new ProductivityAnalyticsPanel();

                contentPanel.add(productivityAnalyticsPanel, key);

            } else if (page.equals("Focus Mode")) {

                focusModePanel = new FocusModePanel();
                contentPanel.add(focusModePanel, key);

            } else if (page.equals("Settings")) {

                settingsPanel = new SettingsPanel(
                        this::refreshDisplayName,
                        this::reloadTheme
                );

                contentPanel.add(settingsPanel, key);

            } else {

                contentPanel.add(
                        new PlaceholderPanel(page), key
                );
            }
        }
    }

    // ==================== SIDEBAR ====================

    private JPanel createSidebar(String[] pages) {

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBackground(Theme.SURFACE);
        sidebar.putClientProperty(UiEffects.SKIP, Boolean.TRUE);

        sidebar.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER),
                        BorderFactory.createEmptyBorder(24, 14, 18, 14)
                )
        );

        sidebar.setLayout(
                new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        JLabel logo = new JLabel("Assignment Tracker");

        logo.setFont(
                Theme.font(Font.BOLD, 15)
        );

        logo.setForeground(Theme.TEXT);
        logo.setIcon(Theme.logoIcon(28));
        logo.setIconTextGap(10);
        logo.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 0));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(28));

        for (String page : pages) {

            JButton button = new JButton(page);

            button.setHorizontalAlignment(
                    SwingConstants.LEFT
            );

            button.setMaximumSize(
                    new Dimension(Integer.MAX_VALUE, 42)
            );

            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.setFocusPainted(false);

            button.setBorder(
                    BorderFactory.createEmptyBorder(
                            8, 13, 8, 8
                    )
            );

            button.putClientProperty("JButton.buttonType", "borderless");
            button.setFont(Theme.font(Font.PLAIN, 13));
            button.setBackground(Theme.SURFACE);
            button.setForeground(Theme.MUTED);

            navButtons.put(page, button);

            button.addActionListener(
                    e -> showPage(page)
            );

            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(2));
        }

        sidebar.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("Personal workspace");

        footer.setForeground(Theme.MUTED);
        footer.setBorder(BorderFactory.createEmptyBorder(0, 13, 0, 0));

        footer.setFont(
                Theme.font(Font.PLAIN, 11)
        );

        sidebar.add(footer);

        return sidebar;
    }

    // ==================== MAIN AREA ====================

    private JPanel createMainArea() {

        JPanel main = new JPanel(
                new BorderLayout(0, 0)
        );

        main.setBackground(Theme.BG);

        JPanel topBar = new JPanel(
                new BorderLayout()
        );

        topBar.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                        BorderFactory.createEmptyBorder(18, 28, 18, 28)
                )
        );

        topBar.setBackground(Theme.SURFACE);
        topBar.putClientProperty(UiEffects.SKIP, Boolean.TRUE);

        greetingLabel.setFont(
                Theme.font(Font.BOLD, 16)
        );

        greetingLabel.setForeground(
                Theme.TEXT
        );

        topBar.add(
                greetingLabel,
                BorderLayout.WEST
        );

        clockLabel.setForeground(
                Theme.MUTED
        );

        topBar.add(clockLabel, BorderLayout.EAST);

        updateClock();

        clockTimer = new Timer(
                1000,
                e -> updateClock()
        );

        clockTimer.start();

        main.add(topBar, BorderLayout.NORTH);
        main.add(contentPanel, BorderLayout.CENTER);

        return main;
    }

    // ==================== DISPLAY NAME ====================

    private void refreshDisplayName() {

        try {

            String name =
                    settingsService.getDisplayName().trim();

            if (name.isEmpty()) {

                greetingLabel.setText("Your personal space");

            } else {

                greetingLabel.setText(
                        "Welcome back, " + name + "!"
                );
            }

        } catch (SQLException e) {

            greetingLabel.setText("Your personal space");

            System.err.println(
                    "Could not load display name: "
                    + e.getMessage()
            );
        }
    }

    // ==================== THEME SWITCH ====================

    /** Rebuilds the window in the newly selected theme, keeping size and position. */
    private void reloadTheme() {

        boolean dark = false;

        try {
            dark = "Dark".equalsIgnoreCase(settingsService.getTheme());
        } catch (SQLException e) {
            System.err.println("Could not load theme setting: " + e.getMessage());
        }

        if (clockTimer != null) clockTimer.stop();
        if (reminderPanel != null) reminderPanel.stopTimers();
        if (focusModePanel != null) focusModePanel.stopTimers();

        java.awt.Rectangle bounds = getBounds();
        int state = getExtendedState();

        Theme.install(dark);

        MainFrame fresh = new MainFrame("Settings");
        fresh.setBounds(bounds);
        fresh.setExtendedState(state);
        fresh.setVisible(true);

        dispose();
    }

    // ==================== CLOCK ====================

    private void updateClock() {

        clockLabel.setText(
                LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern(
                                "EEEE, dd MMM yyyy  |  hh:mm:ss a"
                        )
                )
        );
    }

    // ==================== PAGE NAVIGATION ====================

    private void showPage(String page) {

        String key = pageNames.get(page);

        if (key == null) {
            return;
        }

        // Dashboard
        // Dashboard panel is created once in createPages().

        // Task Manager
        if (page.equals("Task Manager")
                && taskManagerPanel != null) {

            taskManagerPanel.refreshTasks();
        }

        // Daily Planner
        if (page.equals("Daily Planner")
                && dailyPlannerPanel != null) {

            dailyPlannerPanel.refreshTasks();
        }

        // Recurring Tasks
        if (page.equals("Recurring Tasks")
                && recurringTaskPanel != null) {

            recurringTaskPanel.refreshTasks();
        }

        // Reminders
        if (page.equals("Reminders")
                && reminderPanel != null) {

            reminderPanel.refreshReminders();
        }

        // Missed Reminder Report
        if (page.equals("Missed Reminder Report")
                && missedReminderReportPanel != null) {

            missedReminderReportPanel.refreshReport();
        }

        // Assignments
        if (page.equals("Assignments")
                && assignmentPanel != null) {

            assignmentPanel.refreshAssignments();
        }

        // Habit Tracker
        if (page.equals("Habit Tracker")
                && habitTrackerPanel != null) {

            habitTrackerPanel.refreshHabits();
        }

        // Goals
        if (page.equals("Goals & Milestones")
                && goalMilestonePanel != null) {

            goalMilestonePanel.refreshGoals();
        }

        // Events
        if (page.equals("Events")
                && eventPanel != null) {

            eventPanel.refreshEvents();
        }

        // Notes
        if (page.equals("Notes & Lists")
                && notesListPanel != null) {

            notesListPanel.refreshData();
        }

        // Expense Tracker
        if (page.equals("Expense Tracker")
                && expenseTrackerPanel != null) {

            expenseTrackerPanel.refreshData();
        }

        // Analytics
        if (page.equals("Productivity Analytics")
                && productivityAnalyticsPanel != null) {

            productivityAnalyticsPanel.refreshData();
        }

        // Focus Mode
        if (page.equals("Focus Mode")
                && focusModePanel != null) {

            focusModePanel.refreshData();
        }

        // Settings
        if (page.equals("Settings")
                && settingsPanel != null) {

            settingsPanel.refreshData();
        }

        // Highlight the active page in the sidebar
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {

            boolean active = entry.getKey().equals(page);
            JButton b = entry.getValue();

            b.setBackground(active ? Theme.SELECTION : Theme.SURFACE);
            b.setForeground(active ? Theme.ACCENT : Theme.MUTED);
            b.setFont(Theme.font(active ? Font.BOLD : Font.PLAIN, 13));
        }

        // Show selected page
        cardLayout.show(contentPanel, key);

        if (pageFlash == null) {
            pageFlash = new PageFlash(getRootPane(), contentPanel);
        }
        pageFlash.play();
    }
}
