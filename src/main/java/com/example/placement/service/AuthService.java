package com.example.placement.service;

import com.example.placement.config.JwtUtil;
import com.example.placement.entity.Company;
import com.example.placement.entity.Student;
import com.example.placement.entity.User;
import com.example.placement.repository.CompanyRepository;
import com.example.placement.repository.StudentRepository;
import com.example.placement.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {
    private final UserRepository userRepo;
    private final StudentRepository studentRepo;
    private final CompanyRepository companyRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepo, StudentRepository studentRepo, CompanyRepository companyRepo, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.studentRepo = studentRepo;
        this.companyRepo = companyRepo;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public String registerStudent(String email, String rawPassword, String name) {
        if (userRepo.findByEmail(email).isPresent()) throw new RuntimeException("Email exists");
        User u = new User(); u.setEmail(email); u.setPassword(passwordEncoder.encode(rawPassword)); u.setRole("STUDENT");
        User saved = userRepo.save(u);
        Student s = new Student(); s.setUser(saved); s.setName(name); studentRepo.save(s);
        return jwtUtil.generateToken(email+"|STUDENT");
    }

    public String registerCompany(String email, String rawPassword, String companyName) {
        if (userRepo.findByEmail(email).isPresent()) throw new RuntimeException("Email exists");
        User u = new User(); u.setEmail(email); u.setPassword(passwordEncoder.encode(rawPassword)); u.setRole("COMPANY");
        User saved = userRepo.save(u);
        Company c = new Company(); c.setUser(saved); c.setName(companyName); companyRepo.save(c);
        return jwtUtil.generateToken(email+"|COMPANY");
    }

    public String login(String email, String rawPassword) {
        Optional<User> ou = userRepo.findByEmail(email);
        if (ou.isEmpty()) throw new RuntimeException("Invalid credentials");
        User u = ou.get();
        if (!passwordEncoder.matches(rawPassword, u.getPassword())) throw new RuntimeException("Invalid credentials");
        return jwtUtil.generateToken(email+"|"+u.getRole());
    }

    public String findRoleByEmail(String email) {
        return userRepo.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found")).getRole();
    }
}
