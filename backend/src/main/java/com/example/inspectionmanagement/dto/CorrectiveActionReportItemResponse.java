package com.example.inspectionmanagement.dto;

import java.time.LocalDate;

public record CorrectiveActionReportItemResponse(
        Long actionId,
        String title,
        String description,
        String assignedTo,
        LocalDate dueDate,
        LocalDate completedDate,
        String priority,
        String status
) {}
