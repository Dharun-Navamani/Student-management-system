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

    public ApplicationService(ApplicationRepository appRepo, StudentRepository studentRepo, JobRepository jobRepo) {
        this.appRepo = appRepo;
        this.studentRepo = studentRepo;
        this.jobRepo = jobRepo;
    }

    public Application apply(Long studentId, Long jobId) {
        Student s = studentRepo.findById(studentId).orElseThrow();
        Job j = jobRepo.findById(jobId).orElseThrow();
        Application a = new Application(); a.setStudent(s); a.setJob(j);
        return appRepo.save(a);
    }

    public List<Application> getByJob(Long jobId){ return appRepo.findByJobId(jobId); }
    public List<Application> getByStudent(Long studentId){ return appRepo.findByStudentId(studentId); }
    public List<Application> getByCompany(Long companyId) {
        return appRepo.findAll().stream()
                .filter(app -> app.getJob().getCompany().getId().equals(companyId))
                .toList();
    }
    public Application updateStatus(Long id, String status){
        Application a = appRepo.findById(id).orElseThrow(); a.setStatus(status); return appRepo.save(a);
    }
}
