
package com.lifesync.service;

import java.sql.SQLException;
import java.util.List;

import com.lifesync.model.Note;
import com.lifesync.repository.NotesRepository;

public class NoteService {

    private final NotesRepository repository = new NotesRepository();

    public void addNote(Note note) throws SQLException {
        validate(note);
        repository.save(note);
    }

    public List<Note> getAllNotes() throws SQLException {
        return repository.findAll();
    }

    public void updateNote(Note note) throws SQLException {
        validate(note);
        repository.update(note);
    }

    public void deleteNote(int id) throws SQLException {
        repository.delete(id);
    }

    private void validate(Note note) {
        if (note.getTitle() == null || note.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Note title is required.");
        }

        note.setTitle(note.getTitle().trim());

        if (note.getContent() == null) {
            note.setContent("");
        }

        if (note.getCategory() == null || note.getCategory().trim().isEmpty()) {
            note.setCategory("General");
        } else {
            note.setCategory(note.getCategory().trim());
        }
    }
}
