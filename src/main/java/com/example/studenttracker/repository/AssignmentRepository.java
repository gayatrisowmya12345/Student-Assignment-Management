package com.example.studenttracker.repository;

import com.example.studenttracker.entity.Assignment;
import com.example.studenttracker.enums.AssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findByProfessorId(Long professorId);
    List<Assignment> findByStudentId(Long studentId);
    List<Assignment> findByStatus(AssignmentStatus status);
    List<Assignment> findByReminderSentFalseAndEndDateLessThanEqual(LocalDate date);

    void deleteByProfessorId(Long professorId);
    void deleteByStudentId(Long studentId);
}
