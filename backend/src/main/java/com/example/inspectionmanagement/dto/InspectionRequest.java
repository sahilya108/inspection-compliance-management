package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.enums.InspectionPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record InspectionRequest(
        @NotBlank String inspectionCode,
        @NotNull Long templateId,
        @NotNull Long siteId,
        Long assetId,
        @NotNull Long inspectorId,
        @NotNull LocalDate scheduledDate,
        LocalDate dueDate,
        InspectionPriority priority,
        String remarks
) {}