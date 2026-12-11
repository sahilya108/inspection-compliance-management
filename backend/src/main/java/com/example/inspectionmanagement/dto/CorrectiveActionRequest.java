package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.enums.InspectionPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CorrectiveActionRequest(
        @NotNull Long inspectionResultId,
        @NotBlank String actionTitle,
        String description,
        String assignedTo,
        @NotNull LocalDate dueDate,
        InspectionPriority priority
) {}