package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.CorrectiveAction;
import com.example.inspectionmanagement.enums.CorrectiveActionStatus;
import com.example.inspectionmanagement.enums.InspectionPriority;
import java.time.LocalDate;

public record CorrectiveActionResponse(
        Long id,
        Long inspectionResultId,
        String actionTitle,
        String description,
        String assignedTo,
        LocalDate dueDate,
        LocalDate completedDate,
        InspectionPriority priority,
        CorrectiveActionStatus status
) {
    public static CorrectiveActionResponse from(CorrectiveAction a) {
        return new CorrectiveActionResponse(
                a.getId(), a.getInspectionResult().getId(),
                a.getActionTitle(), a.getDescription(), a.getAssignedTo(),
                a.getDueDate(), a.getCompletedDate(), a.getPriority(),
                a.getStatus()
        );
    }
}