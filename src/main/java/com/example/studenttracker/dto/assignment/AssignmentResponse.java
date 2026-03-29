package com.example.studenttracker.dto.assignment;

import com.example.studenttracker.enums.AssignmentStatus;
import com.example.studenttracker.enums.Priority;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
public class AssignmentResponse {
    private Long id;
    private String title;
    private String subject;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private Priority priority;
    private AssignmentStatus status;
    private Long professorId;
    private String professorName;
    private Long studentId;
    private String studentName;
    private String professorRemarks;
    private Integer score;

    private String submittedFileName;
    private String submittedFileType;
}
