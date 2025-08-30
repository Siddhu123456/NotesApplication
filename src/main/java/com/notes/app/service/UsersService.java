package com.notes.app.service;

import com.notes.app.entity.User;
import com.notes.app.repository.UsersRepo;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UsersService {

    private final UsersRepo usersRepo;
    private final PasswordEncoder encoder;

    public UsersService(UsersRepo usersRepo, PasswordEncoder encoder) {
        this.usersRepo = usersRepo;
        this.encoder = encoder;
    }

    // ✅ Safer register method
    public User registerUser(User user) {
        if (usersRepo.findByEmail(user.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already registered");
        }
        user.setPasswordHash(encoder.encode(user.getPasswordHash()));
        return usersRepo.save(user);
    }

    public List<User> getAllUsers() {
        return usersRepo.findAll();
    }

    public Optional<User> findUserById(UUID id) {
        return usersRepo.findById(id);
    }

    public void deleteById(UUID id) {
        usersRepo.deleteById(id);
    }

    public void updateUserPassWord(UUID id, String password) {
        usersRepo.findById(id).ifPresent(u -> {
            u.setPasswordHash(encoder.encode(password));
            usersRepo.save(u);
        });
    }

    public User findByEmail(String email) {
        return usersRepo.findByEmail(email).orElse(null);
    }
}
