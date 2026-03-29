package com.example.studenttracker.config;

import com.example.studenttracker.entity.User;
import com.example.studenttracker.enums.ApprovalStatus;
import com.example.studenttracker.enums.Role;
import com.example.studenttracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUser("admin@studenttracker.com", "System Admin", "+15550000001", Role.ADMIN, ApprovalStatus.APPROVED, "Admin@123");
        seedUser("professor@studenttracker.com", "Approved Professor", "+15550000002", Role.PROFESSOR, ApprovalStatus.APPROVED, "Professor@123");
        seedUser("pendingprof@studenttracker.com", "Pending Professor", "+15550000003", Role.PROFESSOR, ApprovalStatus.PENDING, "Professor@123");
        seedUser("student@studenttracker.com", "Student User", "+15550000004", Role.STUDENT, ApprovalStatus.APPROVED, "Student@123");
    }

    private void seedUser(String email, String fullName, String phoneNumber, Role role,
                          ApprovalStatus approvalStatus, String rawPassword) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        User user = User.builder()
                .email(email)
                .fullName(fullName)
                .phoneNumber(phoneNumber)
                .role(role)
                .approvalStatus(approvalStatus)
                .password(passwordEncoder.encode(rawPassword))
                .build();
        userRepository.save(user);
    }
}
