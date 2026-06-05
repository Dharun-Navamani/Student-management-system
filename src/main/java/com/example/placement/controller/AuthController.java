package com.example.placement.controller;

import com.example.placement.dto.LoginRequest;
import com.example.placement.dto.RegisterRequest;
import com.example.placement.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/register/student")
    public ResponseEntity<?> registerStudent(@Valid @RequestBody RegisterRequest body){
        String token = authService.registerStudent(body.getEmail(), body.getPassword(), body.getName());
        return ResponseEntity.ok(Map.of("token", token, "role", "STUDENT"));
    }

    @PostMapping("/register/company")
    public ResponseEntity<?> registerCompany(@Valid @RequestBody RegisterRequest body){
        String token = authService.registerCompany(body.getEmail(), body.getPassword(), body.getName());
        return ResponseEntity.ok(Map.of("token", token, "role", "COMPANY"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest body){
        String token = authService.login(body.getEmail(), body.getPassword());
        String role = authService.findRoleByEmail(body.getEmail());
        return ResponseEntity.ok(Map.of("token", token, "role", role));
    }
}
