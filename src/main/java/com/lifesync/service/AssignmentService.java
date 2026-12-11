
package com.lifesync.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import com.lifesync.model.Assignment;
import com.lifesync.repository.AssignmentRepository;

public class AssignmentService {

    private final AssignmentRepository repository =
            new AssignmentRepository();

    // Add a new assignment
    public boolean addAssignment(Assignment assignment)
            throws SQLException {

        validateAssignment(assignment);

        return repository.save(assignment);
    }

    // Update an existing assignment
    public boolean updateAssignment(Assignment assignment)
            throws SQLException {

        if (assignment.getId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid assignment ID."
            );
        }

        validateAssignment(assignment);

        return repository.update(assignment);
    }

    // Delete an assignment
    public boolean deleteAssignment(int id) throws SQLException {

        if (id <= 0) {
            return false;
        }

        return repository.delete(id);
    }

    // Get all assignments
    public List<Assignment> getAllAssignments()
            throws SQLException {

        return repository.findAll();
    }

    // Get assignment by ID
    public Optional<Assignment> getAssignmentById(int id)
            throws SQLException {

        return repository.findById(id);
    }

    // Update submission status
    public boolean updateSubmissionStatus(
            int id,
            Assignment.SubmissionStatus status)
            throws SQLException {

        Optional<Assignment> optional =
                repository.findById(id);

        if (optional.isEmpty()) {
            return false;
        }

        Assignment assignment = optional.get();
        assignment.setSubmissionStatus(status);

        return repository.update(assignment);
    }

    // Validate assignment information
    private void validateAssignment(Assignment assignment) {

        if (assignment == null) {
            throw new IllegalArgumentException(
                    "Assignment cannot be empty."
            );
        }

        if (assignment.getSubject() == null
                || assignment.getSubject().isBlank()) {
            throw new IllegalArgumentException(
                    "Subject is required."
            );
        }

        if (assignment.getTotalMarks() != null
                && assignment.getTotalMarks() < 0) {
            throw new IllegalArgumentException(
                    "Total marks cannot be negative."
            );
        }

        if (assignment.getObtainedMarks() != null
                && assignment.getObtainedMarks() < 0) {
            throw new IllegalArgumentException(
                    "Obtained marks cannot be negative."
            );
        }

        if (assignment.getTotalMarks() != null
                && assignment.getObtainedMarks() != null
                && assignment.getObtainedMarks()
                        > assignment.getTotalMarks()) {
            throw new IllegalArgumentException(
                    "Obtained marks cannot exceed total marks."
            );
        }

        if (assignment.getSubmissionStatus() == null) {
            throw new IllegalArgumentException(
                    "Submission status is required."
            );
        }
    }
}
