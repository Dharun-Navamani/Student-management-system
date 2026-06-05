package com.example.placement.controller;

import com.example.placement.entity.Resume;
import com.example.placement.entity.Student;
import com.example.placement.repository.ResumeRepository;
import com.example.placement.service.FileService;
import com.example.placement.service.StudentService;
import com.example.placement.service.UserService;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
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
    private final ResumeRepository resumeRepository;

    public StudentController(StudentService studentService, UserService userService, FileService fileService, ResumeRepository resumeRepository) {
        this.studentService = studentService;
        this.userService = userService;
        this.fileService = fileService;
        this.resumeRepository = resumeRepository;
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
        Student updated = studentService.update(s.getId(), s);
        Resume resume = new Resume();
        resume.setFilename(file.getOriginalFilename());
        resume.setPath(path);
        resume.setStudent(updated);
        resumeRepository.save(resume);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/me/applications")
    public ResponseEntity<?> applications(Authentication auth){
        Student s = userService.findStudentByEmail(auth.getName());
        return ResponseEntity.ok(studentService.getApplications(s.getId()));
    }

    @GetMapping("/me/resume/download")
    public ResponseEntity<FileSystemResource> downloadResume(Authentication auth){
        Student s = userService.findStudentByEmail(auth.getName());
        if (s.getResumePath() == null) return ResponseEntity.notFound().build();
        FileSystemResource resource = new FileSystemResource(fileService.load(s.getResumePath()));
        if (!resource.exists()) return ResponseEntity.notFound().build();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=resume.pdf")
                .body(resource);
    }
}
