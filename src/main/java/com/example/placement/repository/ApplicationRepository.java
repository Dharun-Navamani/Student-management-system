package com.example.placement.repository;

import com.example.placement.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByJobId(Long jobId);
    List<Application> findByStudentId(Long studentId);
    boolean existsByStudentIdAndJobId(Long studentId, Long jobId);
}
