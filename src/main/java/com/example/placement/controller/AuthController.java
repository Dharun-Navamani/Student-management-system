package com.example.placement.controller;

import com.example.placement.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/register/student")
    public ResponseEntity<?> registerStudent(@RequestBody Map<String,String> body){
        String token = authService.registerStudent(body.get("email"), body.get("password"), body.get("name"));
        return ResponseEntity.ok(Map.of("token", token, "role", "STUDENT"));
    }

    @PostMapping("/register/company")
    public ResponseEntity<?> registerCompany(@RequestBody Map<String,String> body){
        String token = authService.registerCompany(body.get("email"), body.get("password"), body.get("name"));
        return ResponseEntity.ok(Map.of("token", token, "role", "COMPANY"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String,String> body){
        String token = authService.login(body.get("email"), body.get("password"));
        String role = authService.findRoleByEmail(body.get("email"));
        return ResponseEntity.ok(Map.of("token", token, "role", role));
    }
}
