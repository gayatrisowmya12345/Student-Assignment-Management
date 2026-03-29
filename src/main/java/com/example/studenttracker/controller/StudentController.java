package com.example.studenttracker.controller;

import com.example.studenttracker.dto.assignment.AssignmentResponse;
import com.example.studenttracker.service.AssignmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.studenttracker.entity.Assignment;

import java.util.List;

@RestController
@RequestMapping("/api/student/assignments")
@RequiredArgsConstructor
public class StudentController {

    private final AssignmentService assignmentService;

    @GetMapping
    public List<AssignmentResponse> list() {
        return assignmentService.getStudentAssignments();
    }

    @PutMapping("/{assignmentId}/complete")
    public AssignmentResponse complete(@PathVariable Long assignmentId) {
        return assignmentService.markCompleted(assignmentId);
    }

    @PostMapping("/{assignmentId}/upload")
    public AssignmentResponse uploadFile(@PathVariable Long assignmentId, @RequestParam("file") MultipartFile file) {
        return assignmentService.uploadFileAndComplete(assignmentId, file);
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
