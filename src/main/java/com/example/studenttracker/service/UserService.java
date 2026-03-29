package com.example.studenttracker.service;

import com.example.studenttracker.entity.User;

import java.util.List;

public interface UserService {
    User getCurrentUser();
    List<User> getPendingProfessors();
    User approveProfessor(Long userId, boolean approved);
    List<User> getStudents();
    List<User> getProfessors();
    void removeUser(Long userId, String remarks);
}
