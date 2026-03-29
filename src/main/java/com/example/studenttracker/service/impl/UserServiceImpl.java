package com.example.studenttracker.service.impl;

import com.example.studenttracker.entity.User;
import com.example.studenttracker.enums.ApprovalStatus;
import com.example.studenttracker.enums.Role;
import com.example.studenttracker.exception.ResourceNotFoundException;
import com.example.studenttracker.repository.AssignmentRepository;
import com.example.studenttracker.repository.UserRepository;
import com.example.studenttracker.security.AppUserDetails;
import com.example.studenttracker.service.NotificationService;
import com.example.studenttracker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AssignmentRepository assignmentRepository;
    private final NotificationService notificationService;

    @Override
    public User getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        AppUserDetails details = (AppUserDetails) principal;
        return details.getUser();
    }

    @Override
    public List<User> getPendingProfessors() {
        return userRepository.findByRoleAndApprovalStatus(Role.PROFESSOR, ApprovalStatus.PENDING);
    }

    @Override
    public User approveProfessor(Long userId, boolean approved) {
        User professor = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Professor not found"));

        professor.setApprovalStatus(approved ? ApprovalStatus.APPROVED : ApprovalStatus.REJECTED);
        userRepository.save(professor);

        notificationService.notifyUser(
                professor.getEmail(),
                professor.getPhoneNumber(),
                "Professor registration update",
                approved ? "Your professor registration was approved." : "Your professor registration was rejected."
        );

        return professor;
    }

    @Override
    public List<User> getStudents() {
        return userRepository.findByRole(Role.STUDENT);
    }

    @Override
    public List<User> getProfessors() {
        return userRepository.findByRole(Role.PROFESSOR);
    }

    @Override
    @Transactional
    public void removeUser(Long userId, String remarks) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getRole() == Role.ADMIN) {
            throw new RuntimeException("Cannot remove an admin user");
        }

        // Delete assignments associated with this user to prevent constraint violations
        if (user.getRole() == Role.PROFESSOR) {
            assignmentRepository.deleteByProfessorId(user.getId());
        } else if (user.getRole() == Role.STUDENT) {
            assignmentRepository.deleteByStudentId(user.getId());
        }

        userRepository.delete(user);

        notificationService.notifyUser(
                user.getEmail(),
                user.getPhoneNumber(),
                "Account Removal Notification",
                "Your account has been removed by the administrator. Remarks: " + remarks
        );
    }
}
