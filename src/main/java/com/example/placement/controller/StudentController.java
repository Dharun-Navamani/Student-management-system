package com.example.placement.controller;

import com.example.placement.entity.Student;
import com.example.placement.service.FileService;
import com.example.placement.service.StudentService;
import com.example.placement.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/student")
public class StudentController {
    private final StudentService studentService;
    private final UserService userService;
    private final FileService fileService;

    public StudentController(StudentService studentService, UserService userService, FileService fileService) {
        this.studentService = studentService;
        this.userService = userService;
        this.fileService = fileService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> profile(Authentication auth){
        return ResponseEntity.ok(userService.findStudentByEmail(auth.getName()));
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateProfile(Authentication auth, @RequestBody Student s){
        Student current = userService.findStudentByEmail(auth.getName());
        return ResponseEntity.ok(studentService.update(current.getId(), s));
    }

    @PostMapping("/me/resume")
    public ResponseEntity<?> uploadResume(Authentication auth, @RequestParam("file") MultipartFile file) throws IOException{
        Student s = userService.findStudentByEmail(auth.getName());
        String path = fileService.store(file);
        s.setResumePath(path);
        return ResponseEntity.ok(studentService.update(s.getId(), s));
    }
}
