
package com.lifesync.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.lifesync.database.DatabaseConnection;
import com.lifesync.model.Note;

public class NotesRepository {

    public void save(Note note) throws SQLException {
        String sql = """
            INSERT INTO notes (title, content, category, pinned)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, note.getTitle());
            ps.setString(2, note.getContent());
            ps.setString(3, note.getCategory());
            ps.setInt(4, note.isPinned() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    public List<Note> findAll() throws SQLException {
        List<Note> notes = new ArrayList<>();

        String sql = """
            SELECT * FROM notes
            ORDER BY pinned DESC, updated_at DESC, created_at DESC
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                notes.add(mapNote(rs));
            }
        }

        return notes;
    }

    public Optional<Note> findById(int id) throws SQLException {
        String sql = "SELECT * FROM notes WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapNote(rs));
                }
            }
        }

        return Optional.empty();
    }

    public void update(Note note) throws SQLException {
        String sql = """
            UPDATE notes
            SET title = ?, content = ?, category = ?,
                pinned = ?, updated_at = CURRENT_TIMESTAMP
            WHERE id = ?
            """;

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, note.getTitle());
            ps.setString(2, note.getContent());
            ps.setString(3, note.getCategory());
            ps.setInt(4, note.isPinned() ? 1 : 0);
            ps.setInt(5, note.getId());

            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM notes WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Note mapNote(ResultSet rs) throws SQLException {
        Note note = new Note(
            rs.getString("title"),
            rs.getString("content"),
            rs.getString("category"),
            rs.getInt("pinned") == 1
        );

        note.setId(rs.getInt("id"));
        note.setCreatedAt(rs.getString("created_at"));
        note.setUpdatedAt(rs.getString("updated_at"));

        return note;
    }
}
