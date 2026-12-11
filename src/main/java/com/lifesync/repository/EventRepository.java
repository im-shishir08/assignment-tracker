
package com.lifesync.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.model.Event;

public class EventRepository {

    // Add a new event
    public void save(Event event) throws SQLException {

        String sql = """
            INSERT INTO events
            (title, description, event_date, event_time, category)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, event.getTitle());
            statement.setString(2, event.getDescription());
            statement.setString(3, event.getEventDate().toString());

            if (event.getEventTime() != null) {
                statement.setString(4, event.getEventTime().toString());
            } else {
                statement.setNull(4, Types.VARCHAR);
            }

            statement.setString(5, event.getCategory());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    event.setId(keys.getInt(1));
                }
            }
        }
    }

    // Get all events
    public List<Event> findAll() throws SQLException {

        List<Event> events = new ArrayList<>();

        String sql = """
            SELECT * FROM events
            ORDER BY event_date ASC, event_time ASC
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                events.add(mapEvent(result));
            }
        }

        return events;
    }

    // Find event by ID
    public Optional<Event> findById(int id) throws SQLException {

        String sql = "SELECT * FROM events WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapEvent(result));
                }
            }
        }

        return Optional.empty();
    }

    // Update event
    public void update(Event event) throws SQLException {

        String sql = """
            UPDATE events
            SET title = ?, description = ?, event_date = ?,
                event_time = ?, category = ?
            WHERE id = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, event.getTitle());
            statement.setString(2, event.getDescription());
            statement.setString(3, event.getEventDate().toString());

            if (event.getEventTime() != null) {
                statement.setString(4, event.getEventTime().toString());
            } else {
                statement.setNull(4, Types.VARCHAR);
            }

            statement.setString(5, event.getCategory());
            statement.setInt(6, event.getId());

            statement.executeUpdate();
        }
    }

    // Delete event
    public void delete(int id) throws SQLException {

        String sql = "DELETE FROM events WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();
        }
    }

    // Map database result to Event object
    private Event mapEvent(ResultSet result) throws SQLException {

        String timeValue = result.getString("event_time");

        Event event = new Event(
                result.getString("title"),
                result.getString("description"),
                LocalDate.parse(result.getString("event_date")),
                timeValue == null ? null : LocalTime.parse(timeValue),
                result.getString("category")
        );

        event.setId(result.getInt("id"));

        return event;
    }
}
