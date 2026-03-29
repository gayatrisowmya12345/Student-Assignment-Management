package com.example.studenttracker.dto.assignment;

import com.example.studenttracker.enums.Priority;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AssignmentRequest {
    @NotBlank
    private String title;

    @NotBlank
    private String subject;

    private String description;

    @NotNull
    @FutureOrPresent
    private LocalDate startDate;

    @NotNull
    @FutureOrPresent
    private LocalDate endDate;

    @NotNull
    private Priority priority;

    private Long studentId;

    private Boolean assignToAll;

    private String professorRemarks;
}
