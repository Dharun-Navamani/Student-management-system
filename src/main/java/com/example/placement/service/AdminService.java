package com.example.placement.service;

import com.example.placement.entity.Admin;
import com.example.placement.repository.AdminRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
    private final AdminRepository adminRepository;

    public AdminService(AdminRepository adminRepository) {
        this.adminRepository = adminRepository;
    }

    public List<Admin> getAll() {
        return adminRepository.findAll();
    }

    public long count() {
        return adminRepository.count();
    }

    public Admin getById(Long id) {
        return adminRepository.findById(id).orElseThrow(() -> new RuntimeException("Admin not found"));
    }

    public Admin save(Admin admin) {
        return adminRepository.save(admin);
    }
}
