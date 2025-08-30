package com.notes.app.dto;

import com.notes.app.entity.Note;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
public class NoteResponse {
    private UUID id;
    private String title;
    private String content;
    private Instant createdAt;
    private Instant updatedAt;
    private Integer version;

    public static NoteResponse fromEntity(Note note) {
        NoteResponse res = new NoteResponse();
        res.id = note.getId();
        res.title = note.getTitle();
        res.content = note.getContent();
        res.createdAt = note.getCreatedAt();
        res.updatedAt = note.getUpdatedAt();
        res.version = note.getVersion();
        return res;
    }
}
