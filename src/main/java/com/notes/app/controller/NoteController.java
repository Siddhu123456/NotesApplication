package com.notes.app.controller;

import com.notes.app.dto.NoteRequest;
import com.notes.app.dto.NoteResponse;
import com.notes.app.entity.Note;
import com.notes.app.entity.User;
import com.notes.app.repository.UsersRepo;
import com.notes.app.service.NoteService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notes")
public class NoteController {

    private final NoteService service;
    private final UsersRepo usersRepo;

    public NoteController(NoteService service, UsersRepo usersRepo) {
        this.service = service;
        this.usersRepo = usersRepo;
    }

    // Helper to get currently authenticated user
    private User currentUser(UserDetails principal) {
        String email = principal.getUsername();
        return usersRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // ✅ GET /api/notes -> List all notes
    @GetMapping
    public List<NoteResponse> list(@AuthenticationPrincipal UserDetails principal) {
        User user = currentUser(principal);
        return service.listNotes(user)
                .stream()
                .map(NoteResponse::fromEntity)
                .toList();
    }

    // ✅ POST /api/notes -> Create note
    @PostMapping
    public NoteResponse create(@AuthenticationPrincipal UserDetails principal,
                               @RequestBody NoteRequest req) {
        User user = currentUser(principal);
        Note note = service.createNote(user, req);
        return NoteResponse.fromEntity(note);
    }

    // ✅ PUT /api/notes/{id} -> Update note
    @PutMapping("/{id}")
    public NoteResponse update(@AuthenticationPrincipal UserDetails principal,
                               @PathVariable UUID id,
                               @RequestBody NoteRequest req) {
        User user = currentUser(principal);
        Note note = service.updateNote(id, req, user);
        return NoteResponse.fromEntity(note);
    }

    // ✅ DELETE /api/notes/{id} -> Soft delete note
    @DeleteMapping("/{id}")
    public void delete(@AuthenticationPrincipal UserDetails principal,
                       @PathVariable UUID id) {
        User user = currentUser(principal);
        service.deleteNote(id, user);
    }
}
