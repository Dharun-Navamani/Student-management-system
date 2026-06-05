package com.example.placement.service;

import com.example.placement.entity.Application;
import com.example.placement.entity.Job;
import com.example.placement.entity.Student;
import com.example.placement.repository.ApplicationRepository;
import com.example.placement.repository.JobRepository;
import com.example.placement.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationService {
    private final ApplicationRepository appRepo;
    private final StudentRepository studentRepo;
    private final JobRepository jobRepo;
    private final EmailNotificationService emailNotificationService;

    public ApplicationService(ApplicationRepository appRepo, StudentRepository studentRepo, JobRepository jobRepo, EmailNotificationService emailNotificationService) {
        this.appRepo = appRepo;
        this.studentRepo = studentRepo;
        this.jobRepo = jobRepo;
        this.emailNotificationService = emailNotificationService;
    }

    public Application apply(Long studentId, Long jobId) {
        if (appRepo.existsByStudentIdAndJobId(studentId, jobId)) {
            throw new RuntimeException("You have already applied for this job");
        }
        Student s = studentRepo.findById(studentId).orElseThrow(() -> new RuntimeException("Student not found"));
        Job j = jobRepo.findById(jobId).orElseThrow(() -> new RuntimeException("Job not found"));
        if (s.getCgpa() == null) {
            throw new RuntimeException("Update your CGPA before applying");
        }
        if (j.getMinCgpa() != null && s.getCgpa() < j.getMinCgpa()) {
            throw new RuntimeException("Your CGPA does not meet this job's eligibility requirement");
        }
        Application a = new Application(); a.setStudent(s); a.setJob(j);
        Application saved = appRepo.save(a);
        if (s.getUser() != null) {
            emailNotificationService.sendApplicationSubmitted(s.getUser().getEmail(), j.getTitle());
        }
        return saved;
    }

    public List<Application> getByJob(Long jobId){ return appRepo.findByJobId(jobId); }
    public List<Application> getByStudent(Long studentId){ return appRepo.findByStudentId(studentId); }
    public List<Application> getByCompany(Long companyId) {
        return appRepo.findAll().stream()
                .filter(app -> app.getJob().getCompany().getId().equals(companyId))
                .toList();
    }
    public Application updateStatus(Long id, String status){
        Application a = appRepo.findById(id).orElseThrow(() -> new RuntimeException("Application not found"));
        a.setStatus(status);
        Application saved = appRepo.save(a);
        if (saved.getStudent().getUser() != null) {
            emailNotificationService.sendApplicationStatusUpdated(saved.getStudent().getUser().getEmail(), saved.getJob().getTitle(), status);
        }
        return saved;
    }
}
