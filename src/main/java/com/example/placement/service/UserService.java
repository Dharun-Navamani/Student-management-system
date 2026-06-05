package com.example.placement.service;

import com.example.placement.entity.Company;
import com.example.placement.entity.Student;
import com.example.placement.entity.User;
import com.example.placement.repository.CompanyRepository;
import com.example.placement.repository.StudentRepository;
import com.example.placement.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;

    public UserService(UserRepository userRepository, StudentRepository studentRepository, CompanyRepository companyRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }

    public Student findStudentByEmail(String email) {
        User user = findByEmail(email);
        return studentRepository.findById(user.getId()).orElseThrow(() -> new RuntimeException("Student profile not found"));
    }

    public Company findCompanyByEmail(String email) {
        User user = findByEmail(email);
        return companyRepository.findById(user.getId()).orElseThrow(() -> new RuntimeException("Company profile not found"));
    }
}
