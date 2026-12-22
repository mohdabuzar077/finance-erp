package com.example.filereader.controller;

import com.example.filereader.dto.LoginRequest;
import com.example.filereader.dto.LoginResponse;
import com.example.filereader.service.JwtService;
import jakarta.annotation.PostConstruct;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtService jwt;
    private final PasswordEncoder encoder;
    private final String username;
    private final String rawPassword;
    private String passwordHash;

    public AuthController(JwtService jwt, PasswordEncoder encoder,
                          @Value("${app.auth.username}") String username,
                          @Value("${app.auth.password}") String rawPassword) {
        this.jwt = jwt;
        this.encoder = encoder;
        this.username = username;
        this.rawPassword = rawPassword;
    }

    @PostConstruct
    void init() {
        this.passwordHash = encoder.encode(rawPassword);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        if (username.equals(req.username()) && encoder.matches(req.password(), passwordHash)) {
            return ResponseEntity.ok(new LoginResponse(jwt.generate(username), username));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid username or password"));
    }
}
