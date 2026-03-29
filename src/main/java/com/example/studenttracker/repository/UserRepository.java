package com.example.studenttracker.repository;

import com.example.studenttracker.entity.User;
import com.example.studenttracker.enums.ApprovalStatus;
import com.example.studenttracker.enums.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    List<User> findByRole(Role role);
    List<User> findByRoleAndApprovalStatus(Role role, ApprovalStatus approvalStatus);
}
