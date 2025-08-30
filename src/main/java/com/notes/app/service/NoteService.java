package com.notes.app.service;

import com.notes.app.dto.NoteRequest;
import com.notes.app.entity.Note;
import com.notes.app.entity.User;
import com.notes.app.exception.ConflictException;
import com.notes.app.repository.NoteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class NoteService {
    private final NoteRepository repo;

    public NoteService(NoteRepository repo) {
        this.repo = repo;
    }

    public List<Note> listNotes(User user) {
        return repo.findByUserAndDeletedFalse(user); // ✅ fixed method
    }

    public Note createNote(User user, NoteRequest req) {
        Note note = new Note();
        note.setUser(user);
        note.setTitle(req.getTitle());
        note.setContent(req.getContent());
        return repo.save(note);
    }

    @Transactional
    public Note updateNote(UUID id, NoteRequest req, User user) {
        Note note = repo.findById(id).orElseThrow();
        if (!note.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Not your note");
        }

        if (!note.getVersion().equals(req.getVersion())) {
            throw new ConflictException("Version mismatch");
        }

        note.setTitle(req.getTitle());
        note.setContent(req.getContent());
        return repo.save(note);
    }

    @Transactional
    public void deleteNote(UUID id, User user) {
        Note note = repo.findById(id).orElseThrow();
        if (!note.getUser().getId().equals(user.getId())) {
            throw new SecurityException("Not your note");
        }

        note.setDeleted(true);
        repo.save(note);
    }
}
