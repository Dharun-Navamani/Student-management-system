package com.example.placement.controller;

import com.example.placement.entity.Application;
import com.example.placement.service.ApplicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/applications")
public class ApplicationController {
    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) { this.applicationService = applicationService; }

    @PostMapping("/apply")
    public ResponseEntity<?> apply(@RequestBody Map<String,Long> body){
        Long studentId = body.get("studentId"); Long jobId = body.get("jobId");
        Application a = applicationService.apply(studentId, jobId);
        return ResponseEntity.ok(a);
    }

    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<Application>> byJob(@PathVariable Long jobId){ return ResponseEntity.ok(applicationService.getByJob(jobId)); }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Application>> byStudent(@PathVariable Long studentId){ return ResponseEntity.ok(applicationService.getByStudent(studentId)); }

    @PostMapping("/status/{id}")
    public ResponseEntity<?> updateStatus(@PathVariable Long id, @RequestBody Map<String,String> body){
        Application a = applicationService.updateStatus(id, body.get("status"));
        return ResponseEntity.ok(a);
    }
}
