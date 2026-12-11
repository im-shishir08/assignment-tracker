package com.lifesync.database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public final class DatabaseSchema {
    private DatabaseSchema() {
    }

    // Version 1 schema. Future structural changes will use versioned migrations.
    private static final List<String> CREATE_TABLES = List.of(
        """
        CREATE TABLE IF NOT EXISTS tasks (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            title TEXT NOT NULL,
            description TEXT,
            task_date TEXT NOT NULL,
            start_time TEXT,
            end_time TEXT,
            deadline TEXT,
            priority TEXT NOT NULL DEFAULT 'MEDIUM'
                CHECK(priority IN ('LOW','MEDIUM','HIGH')),
            category TEXT NOT NULL DEFAULT 'OTHER',
            status TEXT NOT NULL DEFAULT 'PENDING'
                CHECK(status IN ('PENDING','IN_PROGRESS','COMPLETED','CANCELLED')),
            notes TEXT,
            created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
            completed_at TEXT
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS assignments (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            task_id INTEGER UNIQUE,
            subject TEXT NOT NULL,
            submission_status TEXT NOT NULL DEFAULT 'NOT_SUBMITTED',
            FOREIGN KEY(task_id) REFERENCES tasks(id) ON DELETE SET NULL
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS reminders (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            title TEXT NOT NULL,
            description TEXT,
            remind_at TEXT NOT NULL,
            related_task_id INTEGER,
            lead_minutes INTEGER NOT NULL DEFAULT 0,
            enabled INTEGER NOT NULL DEFAULT 1 CHECK(enabled IN (0,1)),
            status TEXT NOT NULL DEFAULT 'SCHEDULED'
                CHECK(status IN ('SCHEDULED','DELIVERED','ACKNOWLEDGED','MISSED','CANCELLED')),
            delivered_at TEXT,
            acknowledged_at TEXT,
            created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
            FOREIGN KEY(related_task_id) REFERENCES tasks(id) ON DELETE SET NULL
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS recurring_tasks (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            title TEXT NOT NULL,
            description TEXT,
            recurrence_type TEXT NOT NULL,
            interval_value INTEGER NOT NULL DEFAULT 1,
            start_date TEXT NOT NULL,
            end_date TEXT,
            next_occurrence TEXT NOT NULL,
            priority TEXT NOT NULL DEFAULT 'MEDIUM',
            category TEXT NOT NULL DEFAULT 'OTHER',
            active INTEGER NOT NULL DEFAULT 1 CHECK(active IN (0,1))
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS recurring_occurrences (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            recurring_task_id INTEGER NOT NULL,
            occurrence_date TEXT NOT NULL,
            task_id INTEGER NOT NULL,
            UNIQUE(recurring_task_id, occurrence_date),
            FOREIGN KEY(recurring_task_id) REFERENCES recurring_tasks(id) ON DELETE CASCADE,
            FOREIGN KEY(task_id) REFERENCES tasks(id) ON DELETE CASCADE
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS habits (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            description TEXT,
            frequency TEXT NOT NULL DEFAULT 'DAILY',
            target_count INTEGER NOT NULL DEFAULT 1,
            active INTEGER NOT NULL DEFAULT 1
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS habit_logs (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            habit_id INTEGER NOT NULL,
            log_date TEXT NOT NULL,
            completed_count INTEGER NOT NULL DEFAULT 0,
            note TEXT,
            UNIQUE(habit_id, log_date),
            FOREIGN KEY(habit_id) REFERENCES habits(id) ON DELETE CASCADE
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS goals (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            title TEXT NOT NULL,
            description TEXT,
            category TEXT,
            priority TEXT NOT NULL DEFAULT 'MEDIUM',
            start_date TEXT NOT NULL,
            target_date TEXT,
            status TEXT NOT NULL DEFAULT 'ACTIVE'
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS milestones (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            goal_id INTEGER NOT NULL,
            title TEXT NOT NULL,
            deadline TEXT,
            completed INTEGER NOT NULL DEFAULT 0 CHECK(completed IN (0,1)),
            completed_at TEXT,
            sort_order INTEGER NOT NULL DEFAULT 0,
            FOREIGN KEY(goal_id) REFERENCES goals(id) ON DELETE CASCADE
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS events (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            title TEXT NOT NULL,
            description TEXT,
            event_date TEXT NOT NULL,
            event_time TEXT,
            category TEXT
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS notes (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            title TEXT NOT NULL,
            content TEXT,
            category TEXT,
            pinned INTEGER NOT NULL DEFAULT 0,
            created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
            updated_at TEXT
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS custom_lists (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS list_items (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            list_id INTEGER NOT NULL,
            item_text TEXT NOT NULL,
            completed INTEGER NOT NULL DEFAULT 0,
            FOREIGN KEY(list_id) REFERENCES custom_lists(id) ON DELETE CASCADE
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS transactions (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            transaction_type TEXT NOT NULL CHECK(transaction_type IN ('INCOME','EXPENSE')),
            amount REAL NOT NULL CHECK(amount >= 0),
            category TEXT NOT NULL,
            transaction_date TEXT NOT NULL,
            description TEXT
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS focus_sessions (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            task_id INTEGER,
            started_at TEXT NOT NULL,
            ended_at TEXT,
            duration_minutes INTEGER NOT NULL DEFAULT 0,
            completed INTEGER NOT NULL DEFAULT 0,
            FOREIGN KEY(task_id) REFERENCES tasks(id) ON DELETE SET NULL
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS task_history (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            task_id INTEGER,
            action TEXT NOT NULL,
            action_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
            details TEXT,
            FOREIGN KEY(task_id) REFERENCES tasks(id) ON DELETE SET NULL
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS reminder_history (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            reminder_id INTEGER,
            action TEXT NOT NULL,
            action_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
            details TEXT,
            FOREIGN KEY(reminder_id) REFERENCES reminders(id) ON DELETE SET NULL
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS settings (
            setting_key TEXT PRIMARY KEY,
            setting_value TEXT NOT NULL
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS monthly_budgets (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            year_month TEXT NOT NULL UNIQUE,
            amount REAL NOT NULL CHECK(amount >= 0)
        )
        """,
        """
        CREATE TABLE IF NOT EXISTS schema_version (
            version INTEGER NOT NULL
        )
        """
    );

    
public static void createTables(Connection connection) throws SQLException {
    try (Statement statement = connection.createStatement()) {
        for (String sql : CREATE_TABLES) {
            statement.execute(sql);
        }

        statement.execute("CREATE INDEX IF NOT EXISTS idx_tasks_date ON tasks(task_date)");
        statement.execute("CREATE INDEX IF NOT EXISTS idx_tasks_status ON tasks(status)");
        statement.execute("CREATE INDEX IF NOT EXISTS idx_reminders_time ON reminders(remind_at)");
        statement.execute("CREATE INDEX IF NOT EXISTS idx_goals_status ON goals(status)");

        statement.execute("""
            INSERT INTO schema_version(version)
            SELECT 1
            WHERE NOT EXISTS (SELECT 1 FROM schema_version)
            """);
    }

    runMigrations(connection);
}

private static void runMigrations(Connection connection) throws SQLException {

    int currentVersion;

    try (Statement statement = connection.createStatement();
         var result = statement.executeQuery(
                 "SELECT MAX(version) FROM schema_version")) {

        currentVersion = result.next() ? result.getInt(1) : 1;
    }

    // Migration 2: Add start_time and end_time to recurring_tasks
    if (currentVersion < 2) {

        try (Statement statement = connection.createStatement()) {

            if (!columnExists(connection, "recurring_tasks", "start_time")) {
                statement.execute(
                    "ALTER TABLE recurring_tasks ADD COLUMN start_time TEXT"
                );
            }

            if (!columnExists(connection, "recurring_tasks", "end_time")) {
                statement.execute(
                    "ALTER TABLE recurring_tasks ADD COLUMN end_time TEXT"
                );
            }

            statement.execute(
                "UPDATE schema_version SET version = 2"
            );
        }
    }

        // Migration 3: Add additional assignment information
    if (currentVersion < 3) {

        try (Statement statement = connection.createStatement()) {

            if (!columnExists(connection, "assignments", "course_code")) {
                statement.execute(
                    "ALTER TABLE assignments ADD COLUMN course_code TEXT"
                );
            }

            if (!columnExists(connection, "assignments", "submission_date")) {
                statement.execute(
                    "ALTER TABLE assignments ADD COLUMN submission_date TEXT"
                );
            }

            if (!columnExists(connection, "assignments", "total_marks")) {
                statement.execute(
                    "ALTER TABLE assignments ADD COLUMN total_marks REAL"
                );
            }

            if (!columnExists(connection, "assignments", "obtained_marks")) {
                statement.execute(
                    "ALTER TABLE assignments ADD COLUMN obtained_marks REAL"
                );
            }

            if (!columnExists(connection, "assignments", "instructions")) {
                statement.execute(
                    "ALTER TABLE assignments ADD COLUMN instructions TEXT"
                );
            }

            statement.execute(
                "UPDATE schema_version SET version = 3"
            );
        }
    }
}



private static boolean columnExists(
        Connection connection,
        String tableName,
        String columnName) throws SQLException {

    String sql = "PRAGMA table_info(" + tableName + ")";

    try (Statement statement = connection.createStatement();
         var result = statement.executeQuery(sql)) {

        while (result.next()) {
            if (columnName.equalsIgnoreCase(
                    result.getString("name"))) {
                return true;
            }
        }
    }

    return false;
}

}
