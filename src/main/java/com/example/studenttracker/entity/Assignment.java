package com.example.studenttracker.entity;

import com.example.studenttracker.enums.AssignmentStatus;
import com.example.studenttracker.enums.Priority;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String subject;

    @Column(length = 3000)
    private String description;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "professor_id")
    private User professor;

    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id")
    private User student;

    private String professorRemarks;
    
    private Integer score;

    @Lob
    @Column(columnDefinition="LONGBLOB")
    private byte[] submittedFile;

    private String submittedFileName;

    private String submittedFileType;

    @Column(nullable = false)
    private boolean reminderSent;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}
