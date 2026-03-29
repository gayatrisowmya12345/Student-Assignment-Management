package com.example.studenttracker.service;

import com.example.studenttracker.dto.assignment.AssignmentRequest;
import com.example.studenttracker.dto.assignment.AssignmentResponse;
import com.example.studenttracker.dto.assignment.ReviewRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AssignmentService {
    List<AssignmentResponse> createAssignment(AssignmentRequest request);
    AssignmentResponse updateAssignment(Long assignmentId, AssignmentRequest request);
    void deleteAssignment(Long assignmentId);
    List<AssignmentResponse> getProfessorAssignments();
    List<AssignmentResponse> getStudentAssignments();
    AssignmentResponse markCompleted(Long assignmentId);
    AssignmentResponse reviewAssignment(Long assignmentId, boolean approved, ReviewRequest request);
    AssignmentResponse uploadFileAndComplete(Long assignmentId, MultipartFile file);
    com.example.studenttracker.entity.Assignment getAssignmentFile(Long assignmentId);
}
