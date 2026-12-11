# Assignment Tracker (LifeSync)

Assignment Tracker is an offline desktop application for managing study and daily life in one place. It is built with Java Swing and stores all data locally in SQLite. The application window shows the name **Assignment Tracker**.

## Features

| Module | What it does |
|---|---|
| Dashboard | Overview of today’s tasks, reminders, assignments, events, goals and habits |
| Daily Planner | Day-by-day view of tasks, sorted by start time |
| Task Manager | Tasks with date, time, deadline, priority, category and status |
| Assignments | Subject, course code, deadline, submission status and marks; each new one creates a linked task |
| Reminders | Pop-up reminders with optional lead time and acknowledgement |
| Recurring Tasks | Daily, weekly or monthly rules that generate tasks |
| Habit Tracker | Targets, daily progress, streaks and history |
| Goals & Milestones | Goal progress calculated from completed milestones |
| Events | Dated events with categories |
| Notes & Lists | Searchable, pinnable notes and custom checklists |
| Expense Tracker | Income, expenses and monthly budget |
| Productivity Analytics | Task, focus, habit and missed-reminder statistics |
| Missed Reminder Report | Reminders that were not acknowledged in time |
| Focus Mode | Focus and break timer with session history |
| Settings | Display name, theme, backup, restore and data deletion |

## Tech stack

- Java 17
- Swing with FlatLaf 3.5.4
- SQLite (sqlite-jdbc 3.46.1.0)
- LGoodDatePicker 11.2.1
- Maven

## Getting started

### Requirements

- JDK 17 or later
- Maven, or IntelliJ IDEA with Maven support
- Internet connection for the first dependency download

### Run from IntelliJ IDEA

1. Open the project folder (the one containing `pom.xml`) as a Maven project.
2. Set the Project SDK to JDK 17 or later.
3. Wait for the dependencies to download.
4. Run `com.lifesync.Main`.

### Run from the terminal

```bash
mvn compile exec:java
```

## Project structure

```
src/main/java/com/lifesync/
├── Main.java      # Entry point
├── gui/           # Screens, dialogs, theme and UI components
├── service/       # Validation and application logic
├── repository/    # SQL queries
├── model/         # Data classes
└── database/      # Connection, schema and migrations
src/main/resources/  # Logo
```

Typical flow: **GUI → Service → Repository → SQLite**. Some screens call a repository directly.

## Data and backup

- The database is created at `data/lifesync.db`, relative to the folder the app is run from.
- Missing tables are created and migrations run at startup.
- Use **Settings → Backup Database** to save a copy.
- **Restore Database** makes a safety copy first. Restart the app afterwards.
- **Delete All Data** clears stored records but keeps the theme setting.

## How reminders work

Reminders are checked every 5 seconds while the app is open. Press **Acknowledge** on the Reminders page; a reminder not acknowledged by about one minute after its time is marked **Missed**.

## Known limitations

- The Dashboard does not refresh after data changes until the window is rebuilt or the app restarts.
- Recurring tasks generated at startup do not appear on the already loaded Dashboard.
- Focus Mode does not use the durations saved in Settings.
- The reminder notification on/off setting is saved but not applied.
