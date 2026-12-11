
package com.lifesync.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import com.lifesync.model.Assignment;
import com.lifesync.model.Event;
import com.lifesync.model.Goal;
import com.lifesync.model.Habit;
import com.lifesync.model.Reminder;
import com.lifesync.model.Task;
import com.lifesync.repository.TaskRepository;
import com.lifesync.service.AssignmentService;
import com.lifesync.service.EventService;
import com.lifesync.service.GoalService;
import com.lifesync.service.HabitService;
import com.lifesync.service.ReminderService;

public class DashboardPanel extends JPanel {

    private final TaskRepository taskRepository = new TaskRepository();
    private final ReminderService reminderService = new ReminderService();
    private final GoalService goalService = new GoalService();
    private final AssignmentService assignmentService = new AssignmentService();
    private final EventService eventService = new EventService();
    private final HabitService habitService = new HabitService();

    private final Color backgroundColor = Theme.BG;
    private final Color panelColor = Theme.SURFACE;
    private final Color borderColor = Theme.BORDER;
    private final Color textColor = Theme.TEXT;
    private final Color mutedColor = Theme.MUTED;
    private final Color accentColor = Theme.ACCENT;

    private JLabel tasksValue;
    private JLabel completedValue;
    private JLabel remindersValue;
    private JLabel goalsValue;

    private JPanel tasksList;
    private JPanel remindersList;
    private JPanel assignmentsList;
    private JPanel eventsList;
    private JPanel goalsList;
    private JPanel habitsList;

    private JLabel dateLabel;
    private JLabel statusLabel;

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final DateTimeFormatter timeFormatter =
            DateTimeFormatter.ofPattern("hh:mm a");

    /** Which page each dashboard box opens when clicked. */
    private static final Map<String, String> TARGET_PAGES = Map.of(
            "Tasks Today", "Daily Planner",
            "Completed Today", "Task Manager",
            "Upcoming Reminders", "Reminders",
            "Active Goals", "Goals & Milestones",
            "Today's Tasks", "Daily Planner",
            "Upcoming Assignments", "Assignments",
            "Upcoming Events", "Events",
            "Daily Habit Progress", "Habit Tracker"
    );

    private Consumer<String> navigator = page -> {};

    /** Called by MainFrame so clicking a box can switch pages. */
    public void setNavigator(Consumer<String> navigator) {
        this.navigator = navigator == null ? page -> {} : navigator;
    }

    private void makeClickable(JPanel box, String title) {
        String target = TARGET_PAGES.get(title);
        if (target == null) return;
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        box.setToolTipText("Open " + target);
        box.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                navigator.accept(target);
            }
        });
    }

    public DashboardPanel() {

        setLayout(new BorderLayout());
        setBackground(backgroundColor);

        setBorder(new EmptyBorder(25, 28, 25, 28));

        buildDashboard();

        refreshData();
    }

    private void buildDashboard() {

        JPanel content = new JPanel();

        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(backgroundColor);

        // Header
        JPanel heading = new JPanel();
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        heading.setOpaque(false);
        heading.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title = new JLabel("Your Dashboard");

        title.setFont(Theme.font(Font.BOLD, 30));
        title.setForeground(textColor);

        dateLabel = new JLabel();

        dateLabel.setFont(Theme.font(Font.PLAIN, 14));
        dateLabel.setForeground(mutedColor);

        statusLabel = new JLabel("Live overview of your LifeSync workspace");

        statusLabel.setFont(Theme.font(Font.PLAIN, 12));
        statusLabel.setForeground(mutedColor);

        heading.add(title);
        heading.add(Box.createVerticalStrut(7));
        heading.add(dateLabel);
        heading.add(Box.createVerticalStrut(5));
        heading.add(statusLabel);

        content.add(heading);
        content.add(Box.createVerticalStrut(25));

        // Statistics cards
        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 14));
        cards.setOpaque(false);
        cards.setAlignmentX(LEFT_ALIGNMENT);

        tasksValue = new JLabel("0");
        completedValue = new JLabel("0");
        remindersValue = new JLabel("0");
        goalsValue = new JLabel("0");

        cards.add(createCard("Tasks Today", tasksValue, "Scheduled for today"));
        cards.add(createCard("Completed Today", completedValue, "Finished tasks"));
        cards.add(createCard("Upcoming Reminders", remindersValue, "Enabled and scheduled"));
        cards.add(createCard("Active Goals", goalsValue, "Currently in progress"));

        content.add(cards);
        content.add(Box.createVerticalStrut(25));

        // Main sections
        JPanel sections = new JPanel(new GridLayout(0, 2, 16, 16));
        sections.setOpaque(false);
        sections.setAlignmentX(LEFT_ALIGNMENT);

        tasksList = createListPanel();
        remindersList = createListPanel();
        assignmentsList = createListPanel();
        eventsList = createListPanel();
        goalsList = createListPanel();
        habitsList = createListPanel();

        sections.add(createSection("Today's Tasks", tasksList));
        sections.add(createSection("Upcoming Reminders", remindersList));
        sections.add(createSection("Upcoming Assignments", assignmentsList));
        sections.add(createSection("Upcoming Events", eventsList));
        sections.add(createSection("Active Goals", goalsList));
        sections.add(createSection("Daily Habit Progress", habitsList));

        content.add(sections);

        JScrollPane scrollPane = new JScrollPane(content);

        scrollPane.setBorder(null);
        scrollPane.setBackground(backgroundColor);
        scrollPane.getViewport().setBackground(backgroundColor);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createCard(
            String title,
            JLabel value,
            String description) {

        JPanel card = new JPanel();

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(panelColor);

        card.setBorder(BorderFactory.createCompoundBorder(
                RoundedBorder.of(borderColor),
                new EmptyBorder(18, 17, 18, 17)
        ));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(Theme.font(Font.PLAIN, 13));
        titleLabel.setForeground(mutedColor);

        value.setFont(Theme.font(Font.BOLD, 31));
        value.setForeground(accentColor);

        JLabel descriptionLabel = new JLabel(description);

        descriptionLabel.setFont(Theme.font(Font.PLAIN, 11));
        descriptionLabel.setForeground(mutedColor);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(value);
        card.add(Box.createVerticalStrut(7));
        card.add(descriptionLabel);
        makeClickable(card, title);

        return card;
    }

    private JPanel createSection(String title, JPanel listPanel) {

        JPanel section = new JPanel(new BorderLayout(0, 12));

        section.setBackground(panelColor);

        section.setBorder(BorderFactory.createCompoundBorder(
                RoundedBorder.of(borderColor),
                new EmptyBorder(17, 17, 17, 17)
        ));

        JLabel heading = new JLabel(title);

        heading.setFont(Theme.font(Font.BOLD, 16));
        heading.setForeground(textColor);

        section.add(heading, BorderLayout.NORTH);
        section.add(listPanel, BorderLayout.CENTER);

        section.setMinimumSize(new Dimension(250, 150));
        makeClickable(section, title);

        return section;
    }

    private JPanel createListPanel() {

        JPanel panel = new JPanel();

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        return panel;
    }

    private void addListItem(
            JPanel panel,
            String title,
            String detail) {

        JPanel item = new JPanel(new BorderLayout(8, 4));

        item.setOpaque(false);
        item.setBorder(new EmptyBorder(7, 0, 7, 0));

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(Theme.font(Font.BOLD, 13));
        titleLabel.setForeground(textColor);

        JLabel detailLabel = new JLabel(detail);

        detailLabel.setFont(Theme.font(Font.PLAIN, 11));
        detailLabel.setForeground(mutedColor);

        item.add(titleLabel, BorderLayout.NORTH);
        item.add(detailLabel, BorderLayout.SOUTH);

        item.setAlignmentX(LEFT_ALIGNMENT);

        panel.add(item);
    }

    private void showEmptyMessage(JPanel panel, String message) {

        JLabel label = new JLabel(message);

        label.setFont(Theme.font(Font.PLAIN, 12));
        label.setForeground(mutedColor);
        label.setBorder(new EmptyBorder(8, 0, 8, 0));

        panel.add(label);
    }

    // ==================== LOAD DATABASE DATA ====================

    public void refreshData() {

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        dateLabel.setText(
                today.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy"))
        );

        clearLists();

        try {

            // Tasks
            List<Task> allTasks = taskRepository.findAll();

            List<Task> todayTasks = allTasks.stream()
                    .filter(task -> today.equals(task.getTaskDate()))
                    .sorted(Comparator.comparing(
                            Task::getStartTime,
                            Comparator.nullsLast(Comparator.naturalOrder())
                    ))
                    .collect(Collectors.toList());

            long completedToday = todayTasks.stream()
                    .filter(task -> task.getStatus() == Task.Status.COMPLETED)
                    .count();

            tasksValue.setText(String.valueOf(todayTasks.size()));
            completedValue.setText(String.valueOf(completedToday));

            if (todayTasks.isEmpty()) {

                showEmptyMessage(tasksList, "No tasks scheduled for today.");

            } else {

                for (Task task : todayTasks) {

                    String time = task.getStartTime() == null
                            ? "No start time"
                            : task.getStartTime().format(timeFormatter);

                    addListItem(
                            tasksList,
                            task.getTitle(),
                            time + "  •  " + task.getStatus().name().replace("_", " ")
                    );
                }
            }

            // Reminders
            List<Reminder> upcomingReminders =
                    reminderService.getAllRemindersForDashboard();

            List<Reminder> filteredReminders = upcomingReminders.stream()
        .filter(Reminder::isEnabled)
        .filter(reminder ->
                reminder.getStatus() == Reminder.Status.SCHEDULED)
        .filter(reminder ->
                !reminder.getRemindAt().isBefore(now))
        .sorted(Comparator.comparing(Reminder::getRemindAt))
        .collect(Collectors.toList());

remindersValue.setText(String.valueOf(filteredReminders.size()));

filteredReminders = filteredReminders.stream()
        .limit(5)
        .collect(Collectors.toList());

            if (filteredReminders.isEmpty()) {

                showEmptyMessage(remindersList, "No upcoming reminders.");

            } else {

                for (Reminder reminder : filteredReminders) {

                    addListItem(
                            remindersList,
                            reminder.getTitle(),
                            reminder.getRemindAt().format(
                                    DateTimeFormatter.ofPattern("dd MMM, hh:mm a")
                            )
                    );
                }
            }

            // Assignments
            List<Assignment> allAssignments =
                    assignmentService.getAllAssignments();

            List<Assignment> upcomingAssignments = allAssignments.stream()
                    .filter(assignment -> assignment.getSubmissionDate() != null)
                    .filter(assignment ->
                            !assignment.getSubmissionDate().isBefore(now))
                    .filter(assignment ->
                            assignment.getSubmissionStatus()
                                    != Assignment.SubmissionStatus.GRADED)
                    .sorted(Comparator.comparing(Assignment::getSubmissionDate))
                    .limit(5)
                    .collect(Collectors.toList());

            if (upcomingAssignments.isEmpty()) {

                showEmptyMessage(assignmentsList, "No upcoming assignments.");

            } else {

                for (Assignment assignment : upcomingAssignments) {

                    String course = assignment.getCourseCode() == null
                            || assignment.getCourseCode().isBlank()
                            ? ""
                            : assignment.getCourseCode() + "  •  ";

                    addListItem(
                            assignmentsList,
                            assignment.getSubject(),
                            course + assignment.getSubmissionDate().format(
                                    DateTimeFormatter.ofPattern("dd MMM, hh:mm a")
                            )
                    );
                }
            }

            // Events
            List<Event> allEvents = eventService.getAllEvents();

            List<Event> upcomingEvents = allEvents.stream()
                    .filter(event -> !event.getEventDate().isBefore(today))
                    .sorted(Comparator.comparing(Event::getEventDate)
                            .thenComparing(
                                    Event::getEventTime,
                                    Comparator.nullsLast(Comparator.naturalOrder())
                            ))
                    .limit(5)
                    .collect(Collectors.toList());

            if (upcomingEvents.isEmpty()) {

                showEmptyMessage(eventsList, "No upcoming events.");

            } else {

                for (Event event : upcomingEvents) {

                    String time = event.getEventTime() == null
                            ? ""
                            : "  •  " + event.getEventTime().format(timeFormatter);

                    addListItem(
                            eventsList,
                            event.getTitle(),
                            event.getEventDate().format(dateFormatter) + time
                    );
                }
            }

            // Goals
            List<Goal> allGoals = goalService.getAllGoals();

            List<Goal> activeGoals = allGoals.stream()
                    .filter(goal -> goal.getStatus() == Goal.Status.ACTIVE)
                    .collect(Collectors.toList());

            goalsValue.setText(String.valueOf(activeGoals.size()));

            if (activeGoals.isEmpty()) {

                showEmptyMessage(goalsList, "No active goals.");

            } else {

                for (Goal goal : activeGoals.stream().limit(5).collect(Collectors.toList())) {

                    int progress = goalService.getGoalProgress(goal.getId());

                    addListItem(
                            goalsList,
                            goal.getTitle(),
                            progress + "% milestone progress"
                    );
                }
            }

            // Habits
            List<Habit> activeHabits = habitService.getActiveHabits();

            if (activeHabits.isEmpty()) {

                showEmptyMessage(habitsList, "No active habits.");

            } else {

                for (Habit habit : activeHabits.stream().limit(5).collect(Collectors.toList())) {

                    int progress =
                            habitService.getTodayProgress(habit.getId());

                    JPanel habitItem = new JPanel(
                            new BorderLayout(8, 5)
                    );

                    habitItem.setOpaque(false);
                    habitItem.setBorder(new EmptyBorder(7, 0, 7, 0));

                    JLabel name = new JLabel(habit.getName());

                    name.setFont(Theme.font(Font.BOLD, 12));
                    name.setForeground(textColor);

                    JLabel percentage = new JLabel(progress + "%");

                    percentage.setFont(Theme.font(Font.BOLD, 11));
                    percentage.setForeground(accentColor);
                    percentage.setHorizontalAlignment(SwingConstants.RIGHT);

                    JPanel top = new JPanel(new BorderLayout());

                    top.setOpaque(false);
                    top.add(name, BorderLayout.WEST);
                    top.add(percentage, BorderLayout.EAST);

                    JProgressBar bar = new JProgressBar(0, 100);

                    bar.setValue(progress);
                    bar.setStringPainted(false);
                    bar.setForeground(accentColor);
                    bar.setBackground(Theme.SURFACE_ALT);
                    bar.setBorderPainted(false);
                    bar.setPreferredSize(new Dimension(100, 7));
                    bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 7));

                    habitItem.add(top, BorderLayout.NORTH);
                    habitItem.add(bar, BorderLayout.SOUTH);

                    habitItem.setAlignmentX(LEFT_ALIGNMENT);

                    habitsList.add(habitItem);
                }
            }

            statusLabel.setText("Your dashboard is up to date.");

        } catch (SQLException e) {

            statusLabel.setText(
                    "Could not load dashboard data: " + e.getMessage()
            );

            statusLabel.setForeground(Theme.DANGER);

            e.printStackTrace();
        }

        revalidate();
        repaint();
    }

    private void clearLists() {

        tasksList.removeAll();
        remindersList.removeAll();
        assignmentsList.removeAll();
        eventsList.removeAll();
        goalsList.removeAll();
        habitsList.removeAll();

        statusLabel.setForeground(mutedColor);
    }
}
