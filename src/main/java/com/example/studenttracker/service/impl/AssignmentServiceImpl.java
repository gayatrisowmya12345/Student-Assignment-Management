package com.example.studenttracker.service.impl;

import com.example.studenttracker.dto.assignment.AssignmentRequest;
import com.example.studenttracker.dto.assignment.AssignmentResponse;
import com.example.studenttracker.dto.assignment.ReviewRequest;
import com.example.studenttracker.entity.Assignment;
import com.example.studenttracker.entity.User;
import com.example.studenttracker.enums.ApprovalStatus;
import com.example.studenttracker.enums.AssignmentStatus;
import com.example.studenttracker.enums.Role;
import com.example.studenttracker.exception.BadRequestException;
import com.example.studenttracker.exception.ResourceNotFoundException;
import com.example.studenttracker.repository.AssignmentRepository;
import com.example.studenttracker.repository.UserRepository;
import com.example.studenttracker.service.AssignmentService;
import com.example.studenttracker.service.NotificationService;
import com.example.studenttracker.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    @Override
    public List<AssignmentResponse> createAssignment(AssignmentRequest request) {
        User professor = userService.getCurrentUser();
        
        List<User> targetStudents;
        if (Boolean.TRUE.equals(request.getAssignToAll())) {
            targetStudents = userRepository.findByRoleAndApprovalStatus(Role.STUDENT, ApprovalStatus.APPROVED);
        } else {
            User student = userRepository.findById(request.getStudentId())
                    .filter(user -> user.getApprovalStatus() == ApprovalStatus.APPROVED)
                    .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
            targetStudents = List.of(student);
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("End date cannot be before start date");
        }

        List<AssignmentResponse> responses = new java.util.ArrayList<>();

        for (User student : targetStudents) {
            Assignment assignment = Assignment.builder()
                    .title(request.getTitle())
                    .subject(request.getSubject())
                    .description(request.getDescription())
                    .startDate(request.getStartDate())
                    .endDate(request.getEndDate())
                    .priority(request.getPriority())
                    .status(AssignmentStatus.PENDING)
                    .professor(professor)
                    .student(student)
                    .professorRemarks(request.getProfessorRemarks())
                    .reminderSent(false)
                    .createdAt(LocalDateTime.now())
                    .build();

            assignmentRepository.save(assignment);

            notificationService.notifyUser(student.getEmail(), student.getPhoneNumber(),
                    "New assignment assigned",
                    "Professor " + professor.getFullName() + " assigned: " + assignment.getTitle());
                    
            responses.add(mapToResponse(assignment));
        }

        return responses;
    }

    @Override
    public AssignmentResponse updateAssignment(Long assignmentId, AssignmentRequest request) {
        Assignment assignment = getProfessorOwnedAssignment(assignmentId);
        User student = userRepository.findById(request.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        assignment.setTitle(request.getTitle());
        assignment.setSubject(request.getSubject());
        assignment.setDescription(request.getDescription());
        assignment.setStartDate(request.getStartDate());
        assignment.setEndDate(request.getEndDate());
        assignment.setPriority(request.getPriority());
        assignment.setStudent(student);
        assignment.setProfessorRemarks(request.getProfessorRemarks());
        assignmentRepository.save(assignment);

        notificationService.notifyUser(student.getEmail(), student.getPhoneNumber(),
                "Assignment updated",
                "Professor updated assignment: " + assignment.getTitle());

        return mapToResponse(assignment);
    }

    @Override
    public void deleteAssignment(Long assignmentId) {
        Assignment assignment = getProfessorOwnedAssignment(assignmentId);
        assignmentRepository.delete(assignment);
        notificationService.notifyUser(assignment.getStudent().getEmail(), assignment.getStudent().getPhoneNumber(),
                "Assignment deleted",
                "Assignment deleted: " + assignment.getTitle());
    }

    @Override
    public List<AssignmentResponse> getProfessorAssignments() {
        User professor = userService.getCurrentUser();
        return assignmentRepository.findByProfessorId(professor.getId()).stream().map(this::mapToResponse).toList();
    }

    @Override
    public List<AssignmentResponse> getStudentAssignments() {
        User student = userService.getCurrentUser();
        return assignmentRepository.findByStudentId(student.getId()).stream().map(this::mapToResponse).toList();
    }

    @Override
    public AssignmentResponse markCompleted(Long assignmentId) {
        User student = userService.getCurrentUser();
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (!assignment.getStudent().getId().equals(student.getId())) {
            throw new BadRequestException("You cannot update this assignment");
        }

        if (java.time.LocalDate.now().isAfter(assignment.getEndDate())) {
            throw new BadRequestException("Deadline passed: you cannot submit this assignment");
        }

        assignment.setStatus(AssignmentStatus.COMPLETED);
        assignmentRepository.save(assignment);

        notificationService.notifyUser(assignment.getProfessor().getEmail(), assignment.getProfessor().getPhoneNumber(),
                "Assignment completed by student",
                student.getFullName() + " marked assignment as completed: " + assignment.getTitle());

        return mapToResponse(assignment);
    }

    @Override
    public AssignmentResponse reviewAssignment(Long assignmentId, boolean approved, ReviewRequest request) {
        Assignment assignment = getProfessorOwnedAssignment(assignmentId);
        assignment.setProfessorRemarks(request.getRemarks());
        
        if (request.getScore() != null) {
            assignment.setScore(request.getScore());
        }

        assignment.setStatus(approved ? AssignmentStatus.CLOSED : AssignmentStatus.IN_PROGRESS);
        assignmentRepository.save(assignment);

        String statusStr = approved ? "approved" : "rejected";
        String emailBody = String.format(
                "Hello %s,\n\nYour assignment \"%s\" has been %s.\n\nScore: %s/100\nFeedback: %s\n\n- Professor %s",
                assignment.getStudent().getFullName().split(" ")[0],
                assignment.getTitle(),
                statusStr,
                assignment.getScore() != null ? assignment.getScore() : "N/A",
                request.getRemarks(),
                assignment.getProfessor().getFullName()
        );

        notificationService.notifyUser(assignment.getStudent().getEmail(), assignment.getStudent().getPhoneNumber(),
                "Assignment " + statusStr,
                emailBody);

        return mapToResponse(assignment);
    }

    @Override
    public AssignmentResponse uploadFileAndComplete(Long assignmentId, MultipartFile file) {
        User student = userService.getCurrentUser();
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (!assignment.getStudent().getId().equals(student.getId())) {
            throw new BadRequestException("You cannot update this assignment");
        }

        if (java.time.LocalDate.now().isAfter(assignment.getEndDate())) {
            throw new BadRequestException("Deadline passed: you cannot upload files for this assignment");
        }

        try {
            assignment.setSubmittedFile(file.getBytes());
            assignment.setSubmittedFileName(file.getOriginalFilename());
            assignment.setSubmittedFileType(file.getContentType());
        } catch (IOException e) {
            throw new BadRequestException("Failed to process file upload");
        }

        assignment.setStatus(AssignmentStatus.COMPLETED);
        assignmentRepository.save(assignment);

        notificationService.notifyUser(assignment.getProfessor().getEmail(), assignment.getProfessor().getPhoneNumber(),
                "Assignment completed by student with file",
                student.getFullName() + " submitted a file and marked assignment as completed: " + assignment.getTitle());

        return mapToResponse(assignment);
    }

    @Override
    public Assignment getAssignmentFile(Long assignmentId) {
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        User currentUser = userService.getCurrentUser();
        if (!assignment.getStudent().getId().equals(currentUser.getId()) &&
            !assignment.getProfessor().getId().equals(currentUser.getId())) {
            throw new BadRequestException("You cannot access this file");
        }

        if (assignment.getSubmittedFile() == null) {
            throw new ResourceNotFoundException("No file attached to this assignment");
        }

        return assignment;
    }

    private Assignment getProfessorOwnedAssignment(Long assignmentId) {
        User professor = userService.getCurrentUser();
        Assignment assignment = assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        if (!assignment.getProfessor().getId().equals(professor.getId())) {
            throw new BadRequestException("You cannot access this assignment");
        }
        return assignment;
    }

    private AssignmentResponse mapToResponse(Assignment assignment) {
        return AssignmentResponse.builder()
                .id(assignment.getId())
                .title(assignment.getTitle())
                .subject(assignment.getSubject())
                .description(assignment.getDescription())
                .startDate(assignment.getStartDate())
                .endDate(assignment.getEndDate())
                .priority(assignment.getPriority())
                .status(assignment.getStatus())
                .professorId(assignment.getProfessor().getId())
                .professorName(assignment.getProfessor().getFullName())
                .studentId(assignment.getStudent().getId())
                .studentName(assignment.getStudent().getFullName())
                .professorRemarks(assignment.getProfessorRemarks())
                .score(assignment.getScore())
                .submittedFileName(assignment.getSubmittedFileName())
                .submittedFileType(assignment.getSubmittedFileType())
                .build();
    }
}
