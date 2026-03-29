package com.example.studenttracker.controller;

import com.example.studenttracker.dto.assignment.AssignmentRequest;
import com.example.studenttracker.dto.assignment.AssignmentResponse;
import com.example.studenttracker.dto.assignment.ReviewRequest;
import com.example.studenttracker.entity.User;
import com.example.studenttracker.service.AssignmentService;
import com.example.studenttracker.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import com.example.studenttracker.entity.Assignment;

import java.util.List;

@RestController
@RequestMapping("/api/professor/assignments")
@RequiredArgsConstructor
public class ProfessorController {

    private final AssignmentService assignmentService;
    private final UserService userService;

    @PostMapping
    public List<AssignmentResponse> create(@Valid @RequestBody AssignmentRequest request) {
        return assignmentService.createAssignment(request);
    }

    @PutMapping("/{assignmentId}")
    public AssignmentResponse update(@PathVariable Long assignmentId,
                                     @Valid @RequestBody AssignmentRequest request) {
        return assignmentService.updateAssignment(assignmentId, request);
    }

    @DeleteMapping("/{assignmentId}")
    public void delete(@PathVariable Long assignmentId) {
        assignmentService.deleteAssignment(assignmentId);
    }

    @GetMapping
    public List<AssignmentResponse> list() {
        return assignmentService.getProfessorAssignments();
    }

    @GetMapping("/students")
    public List<User> students() {
        return userService.getStudents();
    }

    @PutMapping("/{assignmentId}/approve")
    public AssignmentResponse approve(@PathVariable Long assignmentId,
                                      @Valid @RequestBody ReviewRequest request) {
        return assignmentService.reviewAssignment(assignmentId, true, request);
    }

    @PutMapping("/{assignmentId}/reject")
    public AssignmentResponse reject(@PathVariable Long assignmentId,
                                     @Valid @RequestBody ReviewRequest request) {
        return assignmentService.reviewAssignment(assignmentId, false, request);
    }

    @GetMapping("/{assignmentId}/download")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long assignmentId) {
        Assignment assignment = assignmentService.getAssignmentFile(assignmentId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + assignment.getSubmittedFileName() + "\"")
                .contentType(MediaType.parseMediaType(assignment.getSubmittedFileType()))
                .body(assignment.getSubmittedFile());
    }
}
