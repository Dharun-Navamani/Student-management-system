package com.example.placement.service;

import com.example.placement.entity.Company;
import com.example.placement.entity.Job;
import com.example.placement.repository.CompanyRepository;
import com.example.placement.repository.JobRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class JobService {
    private final JobRepository jobRepo;
    private final CompanyRepository companyRepo;

    public JobService(JobRepository jobRepo, CompanyRepository companyRepo) {
        this.jobRepo = jobRepo;
        this.companyRepo = companyRepo;
    }

    public Job postJob(Long companyId, Job job) {
        Company c = companyRepo.findById(companyId).orElseThrow();
        job.setCompany(c);
        return jobRepo.save(job);
    }

    public Page<Job> search(String q, int page, int size, Double minCgpa, String sortBy, String sortDir) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(direction, sortBy);
        Page<Job> pageResults = jobRepo.findByTitleContainingIgnoreCaseOrDescriptionContainingIgnoreCase(q,q, PageRequest.of(page,size, sort));
        if (minCgpa == null) return pageResults;
        List<Job> filtered = pageResults.getContent().stream()
                .filter(job -> job.getMinCgpa() == null || job.getMinCgpa() <= minCgpa)
                .collect(Collectors.toList());
        return new PageImpl<>(filtered, pageResults.getPageable(), filtered.size());
    }

    public Page<Job> findByCompany(Long companyId, int page, int size) {
        return jobRepo.findAllByCompanyId(companyId, PageRequest.of(page, size));
    }

    public Job updateJob(Long id, Job job) {
        Job existing = jobRepo.findById(id).orElseThrow();
        existing.setTitle(job.getTitle());
        existing.setDescription(job.getDescription());
        existing.setMinCgpa(job.getMinCgpa());
        return jobRepo.save(existing);
    }

    public Optional<Job> findById(Long id){ return jobRepo.findById(id); }
    public void delete(Long id){ jobRepo.deleteById(id); }
}
