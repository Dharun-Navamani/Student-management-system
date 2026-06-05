package com.example.placement.controller;

import com.example.placement.entity.Company;
import com.example.placement.entity.Job;
import com.example.placement.entity.Student;
import com.example.placement.repository.CompanyRepository;
import com.example.placement.repository.JobRepository;
import com.example.placement.repository.StudentRepository;
import com.example.placement.repository.UserRepository;
import com.example.placement.service.ReportService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final ReportService reportService;

    public AdminController(UserRepository userRepository, StudentRepository studentRepository, CompanyRepository companyRepository, JobRepository jobRepository, ReportService reportService) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.reportService = reportService;
    }

    @GetMapping("/stats")
    public ResponseEntity<?> stats(){
        return ResponseEntity.ok(
                java.util.Map.of(
                        "users", userRepository.count(),
                        "students", studentRepository.count(),
                        "companies", companyRepository.count(),
                        "jobs", jobRepository.count()
                )
        );
    }

    @GetMapping("/students")
    public List<Student> students() { return studentRepository.findAll(); }

    @GetMapping("/companies")
    public List<Company> companies() { return companyRepository.findAll(); }

    @GetMapping("/jobs")
    public List<Job> jobs() { return jobRepository.findAll(); }

    @GetMapping("/report/excel")
    public ResponseEntity<ByteArrayResource> exportExcel() throws IOException {
        byte[] content = reportService.generateExcelReport();
        ByteArrayResource resource = new ByteArrayResource(content);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=placement_report.xlsx")
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(resource);
    }
}
