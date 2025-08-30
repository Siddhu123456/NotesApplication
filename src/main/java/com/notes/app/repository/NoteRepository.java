package com.notes.app.repository;

import com.notes.app.entity.Note;
import com.notes.app.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface NoteRepository extends JpaRepository<Note, UUID> {
    List<Note> findByUserAndDeletedFalse(User user);
}

