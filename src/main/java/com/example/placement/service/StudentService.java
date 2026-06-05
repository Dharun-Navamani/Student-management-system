package com.example.placement.service;

import com.example.placement.entity.Student;
import com.example.placement.repository.ApplicationRepository;
import com.example.placement.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {
    private final StudentRepository studentRepository;
    private final ApplicationRepository applicationRepository;

    public StudentService(StudentRepository studentRepository, ApplicationRepository applicationRepository) {
        this.studentRepository = studentRepository;
        this.applicationRepository = applicationRepository;
    }

    public List<Student> getAll() {
        return studentRepository.findAll();
    }

    public Student getById(Long id) {
        return studentRepository.findById(id).orElseThrow(() -> new RuntimeException("Student not found"));
    }

    public Student update(Long id, Student updated) {
        Student existing = getById(id);
        existing.setName(updated.getName());
        existing.setBranch(updated.getBranch());
        existing.setCgpa(updated.getCgpa());
        if (updated.getResumePath() != null) {
            existing.setResumePath(updated.getResumePath());
        }
        return studentRepository.save(existing);
    }

    public List<com.example.placement.entity.Application> getApplications(Long studentId) {
        return applicationRepository.findByStudentId(studentId);
    }
}
