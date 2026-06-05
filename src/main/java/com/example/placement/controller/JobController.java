package com.example.placement.controller;

import com.example.placement.dto.JobRequest;
import com.example.placement.entity.Job;
import com.example.placement.service.JobService;
import jakarta.validation.Valid;
import jakarta.validation.groups.Default;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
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
                                    @RequestParam(required = false) Double minCgpa,
                                    @RequestParam(defaultValue = "postedAt") String sortBy,
                                    @RequestParam(defaultValue = "desc") String sortDir) {
        Page<Job> p = jobService.search(q, page, size, minCgpa, sortBy, sortDir);
        return ResponseEntity.ok(p);
    }

    @GetMapping("/company/{companyId}")
    public ResponseEntity<?> listByCompany(@PathVariable Long companyId,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(jobService.findByCompany(companyId, page, size));
    }

    @PostMapping
    public ResponseEntity<?> postJob(@Validated({Default.class, JobRequest.Create.class}) @RequestBody JobRequest request) {
        Job job = toJob(request);
        Job saved = jobService.postJob(request.getCompanyId(), job);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateJob(@PathVariable Long id, @Valid @RequestBody JobRequest request) {
        Job updated = jobService.updateJob(id, toJob(request));
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteJob(@PathVariable Long id){ jobService.delete(id); return ResponseEntity.ok(Map.of("deleted", id)); }

    private Job toJob(JobRequest request) {
        Job job = new Job();
        job.setTitle(request.getTitle());
        job.setDescription(request.getDescription());
        job.setMinCgpa(request.getMinCgpa());
        return job;
    }
}
