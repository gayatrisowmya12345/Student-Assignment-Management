package com.example.studenttracker.controller;

import com.example.studenttracker.entity.User;
import com.example.studenttracker.repository.AssignmentRepository;
import com.example.studenttracker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;
    private final AssignmentRepository assignmentRepository;

    @GetMapping("/pending-professors")
    public List<User> getPendingProfessors() {
        return userService.getPendingProfessors();
    }

    @GetMapping("/students")
    public List<User> getStudents() {
        return userService.getStudents();
    }

    @GetMapping("/professors")
    public List<User> getProfessors() {
        return userService.getProfessors();
    }

    @PutMapping("/professors/{userId}/approval")
    public User updateProfessorApproval(@PathVariable Long userId, @RequestParam boolean approved) {
        return userService.approveProfessor(userId, approved);
    }

    @DeleteMapping("/users/{userId}")
    public void removeUser(@PathVariable Long userId, @RequestParam String remarks) {
        userService.removeUser(userId, remarks);
    }

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() {
        return Map.of(
                "pendingProfessors", userService.getPendingProfessors().size(),
                "students", userService.getStudents().size(),
                "professors", userService.getProfessors().size(),
                "totalAssignments", assignmentRepository.count()
        );
    }
}
