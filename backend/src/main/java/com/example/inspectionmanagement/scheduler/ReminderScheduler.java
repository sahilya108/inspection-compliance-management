package com.example.inspectionmanagement.scheduler;

import com.example.inspectionmanagement.entity.*;
import com.example.inspectionmanagement.enums.*;
import com.example.inspectionmanagement.repository.*;
import com.example.inspectionmanagement.service.NotificationService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class ReminderScheduler {

    private final InspectionRepository inspectionRepository;
    private final CorrectiveActionRepository actionRepository;
    private final ComplianceAssessmentRepository assessmentRepository;
    private final NotificationService notificationService;
    private final UserRepository userRepository;


    @Value("${app.notifications.reminder-days-before:1}")
    private int reminderDaysBefore;

    public ReminderScheduler(
            InspectionRepository inspectionRepository,
            CorrectiveActionRepository actionRepository,
            ComplianceAssessmentRepository assessmentRepository,
            NotificationService notificationService,
            UserRepository userRepository) {

        this.inspectionRepository = inspectionRepository;
        this.actionRepository = actionRepository;
        this.assessmentRepository = assessmentRepository;
        this.notificationService = notificationService;
        this.userRepository = userRepository;

    }

    // Runs every day at 9:00 AM.
    @Scheduled(cron = "${app.notifications.reminder-cron:0 0 9 * * *}")
    public void sendDailyReminders() {

        LocalDate today = LocalDate.now();
        LocalDate reminderDate = today.plusDays(reminderDaysBefore);

        sendInspectionReminders(today, reminderDate);
        sendCorrectiveActionReminders(today);
        sendComplianceReminders(today, reminderDate);
    }

    private void sendInspectionReminders(
            LocalDate today,
            LocalDate reminderDate) {

        for (Inspection i : inspectionRepository.findAll()) {

            if (i.getDueDate() == null
                    || i.getInspector() == null
                    || i.getStatus() == InspectionStatus.COMPLETED
                    || i.getStatus() == InspectionStatus.CANCELLED) {
                continue;
            }

            Long userId = i.getInspector().getId();

            if (i.getDueDate().equals(reminderDate)) {

                notificationService.createNotification(
                        userId,
                        NotificationType.INSPECTION_DUE,
                        NotificationPriority.HIGH,
                        "Inspection Due Soon",
                        "Inspection " + i.getInspectionCode()
                                + " is due on " + i.getDueDate(),
                        "INSPECTION",
                        i.getId(),
                        "INSPECTION_DUE_" + i.getId() + "_" + reminderDate
                );
            }

            if (i.getDueDate().isBefore(today)) {

                notificationService.createNotification(
                        userId,
                        NotificationType.INSPECTION_OVERDUE,
                        NotificationPriority.CRITICAL,
                        "Inspection Overdue",
                        "Inspection " + i.getInspectionCode()
                                + " is overdue.",
                        "INSPECTION",
                        i.getId(),
                        "INSPECTION_OVERDUE_" + i.getId() + "_" + today
                );
            }
        }
    }

    private void sendCorrectiveActionReminders(LocalDate today) {

        LocalDate reminderDate = today.plusDays(reminderDaysBefore);

        for (CorrectiveAction a : actionRepository.findAll()) {

            if (a.getDueDate() == null
                    || a.getStatus() == CorrectiveActionStatus.COMPLETED
                    || a.getStatus() == CorrectiveActionStatus.CANCELLED
                    || a.getAssignedTo() == null
                    || a.getAssignedTo().isBlank()) {
                continue;
            }

            User assignedUser = userRepository.findByEmail(a.getAssignedTo())
                    .orElse(null);

            if (assignedUser == null || !assignedUser.isActive()) {
                continue;
            }

            if (a.getDueDate().equals(reminderDate)) {
                notificationService.createNotification(
                        assignedUser.getId(),
                        NotificationType.CORRECTIVE_ACTION_ASSIGNED,
                        NotificationPriority.HIGH,
                        "Corrective Action Due Soon",
                        a.getActionTitle() + " is due on " + a.getDueDate(),
                        "CORRECTIVE_ACTION",
                        a.getId(),
                        "ACTION_DUE_" + a.getId() + "_" + reminderDate
                );
            }

            if (a.getDueDate().isBefore(today)) {
                notificationService.createNotification(
                        assignedUser.getId(),
                        NotificationType.CORRECTIVE_ACTION_OVERDUE,
                        NotificationPriority.CRITICAL,
                        "Corrective Action Overdue",
                        a.getActionTitle() + " is overdue.",
                        "CORRECTIVE_ACTION",
                        a.getId(),
                        "ACTION_OVERDUE_" + a.getId() + "_" + today
                );
            }
        }
    }

    private void sendComplianceReminders(
            LocalDate today,
            LocalDate reminderDate) {

        for (ComplianceAssessment a : assessmentRepository.findAll()) {

            if (a.getDueDate() == null
                    || a.getStatus() != ComplianceStatus.PENDING) {
                continue;
            }

            Long userId = a.getAssignedTo().getId();

            if (a.getDueDate().equals(reminderDate)) {

                notificationService.createNotification(
                        userId,
                        NotificationType.COMPLIANCE_DUE,
                        NotificationPriority.HIGH,
                        "Compliance Assessment Due Soon",
                        "Compliance assessment " + a.getId()
                                + " is due on " + a.getDueDate(),
                        "COMPLIANCE",
                        a.getId(),
                        "COMPLIANCE_DUE_" + a.getId() + "_" + reminderDate
                );
            }

            if (a.getDueDate().isBefore(today)) {

                notificationService.createNotification(
                        userId,
                        NotificationType.COMPLIANCE_OVERDUE,
                        NotificationPriority.CRITICAL,
                        "Compliance Assessment Overdue",
                        "Compliance assessment " + a.getId()
                                + " is overdue.",
                        "COMPLIANCE",
                        a.getId(),
                        "COMPLIANCE_OVERDUE_" + a.getId() + "_" + today
                );
            }
        }
    }
}