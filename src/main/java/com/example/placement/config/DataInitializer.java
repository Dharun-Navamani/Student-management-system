package com.example.placement.config;

import com.example.placement.entity.Admin;
import com.example.placement.entity.Application;
import com.example.placement.entity.Company;
import com.example.placement.entity.Job;
import com.example.placement.entity.Student;
import com.example.placement.entity.User;
import com.example.placement.repository.AdminRepository;
import com.example.placement.repository.ApplicationRepository;
import com.example.placement.repository.CompanyRepository;
import com.example.placement.repository.JobRepository;
import com.example.placement.repository.StudentRepository;
import com.example.placement.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(2)
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final AdminRepository adminRepository;
    private final StudentRepository studentRepository;
    private final CompanyRepository companyRepository;
    private final JobRepository jobRepository;
    private final ApplicationRepository applicationRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           AdminRepository adminRepository,
                           StudentRepository studentRepository,
                           CompanyRepository companyRepository,
                           JobRepository jobRepository,
                           ApplicationRepository applicationRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
        this.studentRepository = studentRepository;
        this.companyRepository = companyRepository;
        this.jobRepository = jobRepository;
        this.applicationRepository = applicationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        User adminUser = getOrCreateUser("admin@placement.com", "Admin@123", "ADMIN");
        if (adminRepository.findById(adminUser.getId()).isEmpty()) {
            Admin admin = new Admin();
            admin.setUser(adminUser);
            admin.setName("Placement Admin");
            admin.setPhone("9999999999");
            adminRepository.save(admin);
        }

        User studentUser = getOrCreateUser("student@placement.com", "Student@123", "STUDENT");
        Student student = studentRepository.findById(studentUser.getId()).orElseGet(() -> {
            Student sample = new Student();
            sample.setUser(studentUser);
            sample.setName("Sample Student");
            sample.setBranch("Computer Science");
            sample.setCgpa(8.5);
            return studentRepository.save(sample);
        });

        User companyUser = getOrCreateUser("company@placement.com", "Company@123", "COMPANY");
        Company company = companyRepository.findById(companyUser.getId()).orElseGet(() -> {
            Company sample = new Company();
            sample.setUser(companyUser);
            sample.setName("Sample Technologies");
            sample.setDescription("Campus recruitment partner");
            sample.setWebsite("https://example.com");
            return companyRepository.save(sample);
        });

        Job job = jobRepository.findAllByCompanyId(company.getId(), org.springframework.data.domain.PageRequest.of(0, 1))
                .stream()
                .findFirst()
                .orElseGet(() -> {
                    Job sample = new Job();
                    sample.setCompany(company);
                    sample.setTitle("Java Developer Intern");
                    sample.setDescription("Build and maintain Spring Boot placement workflows.");
                    sample.setMinCgpa(7.0);
                    return jobRepository.save(sample);
                });

        if (!applicationRepository.existsByStudentIdAndJobId(student.getId(), job.getId())) {
            Application application = new Application();
            application.setStudent(student);
            application.setJob(job);
            applicationRepository.save(application);
        }

        userRepository.findAll().forEach(user -> {
            if ("STUDENT".equals(user.getRole()) && studentRepository.findById(user.getId()).isEmpty()) {
                Student generatedStudent = new Student();
                generatedStudent.setUser(user);
                generatedStudent.setName(user.getEmail());
                studentRepository.save(generatedStudent);
            }
            if ("COMPANY".equals(user.getRole()) && companyRepository.findById(user.getId()).isEmpty()) {
                Company generatedCompany = new Company();
                generatedCompany.setUser(user);
                generatedCompany.setName(user.getEmail());
                companyRepository.save(generatedCompany);
            }
            if ("ADMIN".equals(user.getRole()) && adminRepository.findById(user.getId()).isEmpty()) {
                Admin generatedAdmin = new Admin();
                generatedAdmin.setUser(user);
                generatedAdmin.setName(user.getEmail());
                adminRepository.save(generatedAdmin);
            }
        });
    }

    private User getOrCreateUser(String email, String password, String role) {
        return userRepository.findByEmail(email).orElseGet(() -> {
            User user = new User();
            user.setEmail(email);
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(role);
            return userRepository.save(user);
        });
    }
}
