package com.example.placement.controller;

import com.example.placement.entity.Company;
import com.example.placement.service.CompanyService;
import com.example.placement.service.ApplicationService;
import com.example.placement.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/company")
public class CompanyController {
    private final CompanyService companyService;
    private final ApplicationService applicationService;
    private final UserService userService;

    public CompanyController(CompanyService companyService, ApplicationService applicationService, UserService userService) {
        this.companyService = companyService;
        this.applicationService = applicationService;
        this.userService = userService;
    }

    @GetMapping("/me")
    public ResponseEntity<?> profile(Authentication auth){
        return ResponseEntity.ok(userService.findCompanyByEmail(auth.getName()));
    }

    @PutMapping("/me")
    public ResponseEntity<?> update(Authentication auth, @RequestBody Company c){
        Company current = userService.findCompanyByEmail(auth.getName());
        return ResponseEntity.ok(companyService.update(current.getId(), c));
    }

    @GetMapping("/me/applicants")
    public ResponseEntity<List<?>> applicants(Authentication auth){
        Company current = userService.findCompanyByEmail(auth.getName());
        return ResponseEntity.ok(applicationService.getByCompany(current.getId()));
    }
}
