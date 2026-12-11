
package com.lifesync.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.model.Assignment;

public class AssignmentRepository {

    // Save a new assignment
    
public boolean save(Assignment assignment) throws SQLException {

    String sql = """
        INSERT INTO assignments (
            task_id, subject, course_code, submission_status,
            submission_date, total_marks, obtained_marks, instructions
        )
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;

    try (Connection connection = DatabaseConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        setAssignmentParameters(statement, assignment);

        int rows = statement.executeUpdate();

        if (rows > 0) {
            try (Statement idStatement = connection.createStatement();
                 ResultSet result = idStatement.executeQuery(
                         "SELECT last_insert_rowid()")) {

                if (result.next()) {
                    assignment.setId(result.getInt(1));
                    return true;
                }
            }
        }
    }

    return false;
}


    // Update an existing assignment
    public boolean update(Assignment assignment) throws SQLException {

        String sql = """
            UPDATE assignments
            SET task_id = ?, subject = ?, course_code = ?,
                submission_status = ?, submission_date = ?,
                total_marks = ?, obtained_marks = ?, instructions = ?
            WHERE id = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setAssignmentParameters(statement, assignment);
            statement.setInt(9, assignment.getId());

            return statement.executeUpdate() > 0;
        }
    }

    // Delete an assignment
    public boolean delete(int id) throws SQLException {

        String sql = "DELETE FROM assignments WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;
        }
    }

    // Find all assignments
    public List<Assignment> findAll() throws SQLException {

        List<Assignment> assignments = new ArrayList<>();

        String sql = "SELECT * FROM assignments ORDER BY id DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                assignments.add(mapAssignment(result));
            }
        }

        return assignments;
    }

    // Find assignment by ID
    public Optional<Assignment> findById(int id) throws SQLException {

        String sql = "SELECT * FROM assignments WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapAssignment(result));
                }
            }
        }

        return Optional.empty();
    }

    // Set assignment parameters
    private void setAssignmentParameters(
            PreparedStatement statement,
            Assignment assignment) throws SQLException {

        if (assignment.getTaskId() == null) {
            statement.setNull(1, Types.INTEGER);
        } else {
            statement.setInt(1, assignment.getTaskId());
        }

        statement.setString(2, assignment.getSubject());
        statement.setString(3, assignment.getCourseCode());
        statement.setString(4, assignment.getSubmissionStatus().name());

        if (assignment.getSubmissionDate() == null) {
            statement.setNull(5, Types.VARCHAR);
        } else {
            statement.setString(5, assignment.getSubmissionDate().toString());
        }

        if (assignment.getTotalMarks() == null) {
            statement.setNull(6, Types.REAL);
        } else {
            statement.setDouble(6, assignment.getTotalMarks());
        }

        if (assignment.getObtainedMarks() == null) {
            statement.setNull(7, Types.REAL);
        } else {
            statement.setDouble(7, assignment.getObtainedMarks());
        }

        statement.setString(8, assignment.getInstructions());
    }

    // Convert database row into Assignment object
    private Assignment mapAssignment(ResultSet result) throws SQLException {

        int taskIdValue = result.getInt("task_id");
        Integer taskId = result.wasNull() ? null : taskIdValue;

        String submissionDateValue = result.getString("submission_date");

        LocalDateTime submissionDate = submissionDateValue == null
                ? null
                : LocalDateTime.parse(submissionDateValue);

        double totalMarksValue = result.getDouble("total_marks");
        Double totalMarks = result.wasNull() ? null : totalMarksValue;

        double obtainedMarksValue = result.getDouble("obtained_marks");
        Double obtainedMarks = result.wasNull() ? null : obtainedMarksValue;

        Assignment assignment = new Assignment(
                taskId,
                result.getString("subject"),
                result.getString("course_code"),
                submissionDate,
                totalMarks,
                obtainedMarks,
                result.getString("instructions")
        );

        assignment.setId(result.getInt("id"));

        assignment.setSubmissionStatus(
                Assignment.SubmissionStatus.valueOf(
                        result.getString("submission_status")
                )
        );

        return assignment;
    }
}
