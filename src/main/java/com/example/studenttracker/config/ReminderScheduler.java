package com.example.studenttracker.config;

import com.example.studenttracker.repository.AssignmentRepository;
import com.example.studenttracker.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class ReminderScheduler {

    private final AssignmentRepository assignmentRepository;
    private final NotificationService notificationService;

    @Value("${app.notification.reminder-days-before:1}")
    private int reminderDaysBefore;

    @Scheduled(cron = "0 0 9 * * *")
    public void sendDeadlineReminders() {
        LocalDate targetDate = LocalDate.now().plusDays(reminderDaysBefore);
        assignmentRepository.findByReminderSentFalseAndEndDateLessThanEqual(targetDate)
                .forEach(assignment -> {
                    notificationService.notifyUser(
                            assignment.getStudent().getEmail(),
                            assignment.getStudent().getPhoneNumber(),
                            "Assignment deadline reminder",
                            "Reminder: " + assignment.getTitle() + " is due on " + assignment.getEndDate()
                    );
                    assignment.setReminderSent(true);
                    assignmentRepository.save(assignment);
                });
    }
}
