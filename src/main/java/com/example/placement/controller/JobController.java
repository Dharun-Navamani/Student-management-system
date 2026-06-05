package com.example.placement.controller;

import com.example.placement.entity.Job;
import com.example.placement.service.JobService;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
public class JobController {
    private final JobService jobService;

    public JobController(JobService jobService) { this.jobService = jobService; }

    @GetMapping
    public ResponseEntity<?> search(@RequestParam(defaultValue = "") String q,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "10") int size,
                                    @RequestParam(required = false) Double minCgpa) {
        Page<Job> p = jobService.search(q, page, size, minCgpa);
        return ResponseEntity.ok(p);
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<?> listByCompany(@PathVariable Long companyId,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(jobService.findByCompany(companyId, page, size));
    }

    @PostMapping
    public ResponseEntity<?> postJob(@RequestBody Job job) {
        Long companyId = job.getCompany()!=null?job.getCompany().getId():null;
        if (companyId==null) return ResponseEntity.badRequest().body(Map.of("error","company id required in payload"));
        Job saved = jobService.postJob(companyId, job);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateJob(@PathVariable Long id, @RequestBody Job job) {
        Job updated = jobService.updateJob(id, job);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteJob(@PathVariable Long id){ jobService.delete(id); return ResponseEntity.ok(Map.of("deleted", id)); }
}
