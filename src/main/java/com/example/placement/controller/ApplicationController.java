package com.example.placement.controller;

import com.example.placement.dto.ApplyRequest;
import com.example.placement.dto.StatusUpdateRequest;
import com.example.placement.entity.Application;
import com.example.placement.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/applications")
public class ApplicationController {
    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) { this.applicationService = applicationService; }

    @PostMapping("/apply")
    public ResponseEntity<?> apply(@Valid @RequestBody ApplyRequest body){
        Application a = applicationService.apply(body.getStudentId(), body.getJobId());
        return ResponseEntity.ok(a);
    }

    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<Application>> byJob(@PathVariable Long jobId){ return ResponseEntity.ok(applicationService.getByJob(jobId)); }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Application>> byStudent(@PathVariable Long studentId){ return ResponseEntity.ok(applicationService.getByStudent(studentId)); }

    @PostMapping("/status/{id}")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest body){
        Application a = applicationService.updateStatus(id, body.getStatus());
        return ResponseEntity.ok(a);
    }
}
