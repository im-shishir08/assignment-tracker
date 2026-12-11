
package com.lifesync.service;

import java.sql.SQLException;
import java.util.List;

import com.lifesync.model.Event;
import com.lifesync.repository.EventRepository;

public class EventService {

    private final EventRepository repository = new EventRepository();

    // Add event
    public void addEvent(Event event) throws SQLException {

        validateEvent(event);
        repository.save(event);
    }

    // Get all events
    public List<Event> getAllEvents() throws SQLException {

        return repository.findAll();
    }

    // Get event by ID
    public Event getEventById(int id) throws SQLException {

        return repository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Event not found."));
    }

    // Update event
    public void updateEvent(Event event) throws SQLException {

        validateEvent(event);
        repository.update(event);
    }

    // Delete event
    public void deleteEvent(int id) throws SQLException {

        repository.delete(id);
    }

    // Validate event information
    private void validateEvent(Event event) {

        if (event == null) {
            throw new IllegalArgumentException(
                    "Event cannot be empty.");
        }

        if (event.getTitle() == null
                || event.getTitle().isBlank()) {
            throw new IllegalArgumentException(
                    "Event title is required.");
        }

        if (event.getEventDate() == null) {
            throw new IllegalArgumentException(
                    "Event date is required.");
        }

        if (event.getCategory() == null
                || event.getCategory().isBlank()) {
            throw new IllegalArgumentException(
                    "Event category is required.");
        }
    }
}
