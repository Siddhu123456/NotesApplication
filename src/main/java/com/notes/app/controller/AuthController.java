package com.notes.app.controller;

import com.notes.app.dto.RegisterRequest;
import com.notes.app.dto.LoginRequest;
import com.notes.app.entity.User;
import com.notes.app.service.UsersService;
import com.notes.app.service.JWTservice;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsersService usersService;
    private final PasswordEncoder encoder;
    private final JWTservice jwtService;

    public AuthController(UsersService usersService, PasswordEncoder encoder, JWTservice jwtService) {
        this.usersService = usersService;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPasswordHash(encoder.encode(request.getPassword()));
        usersService.registerUser(user);
        return ResponseEntity.ok("User registered successfully");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        User user = usersService.findByEmail(request.getEmail());
        if (user == null || !encoder.matches(request.getPassword(), user.getPasswordHash())) {
            return ResponseEntity.status(401).body("Invalid credentials");
        }

        String token = jwtService.generateToken(user.getEmail());

        return ResponseEntity.ok(java.util.Map.of("token", token));
    }
}
