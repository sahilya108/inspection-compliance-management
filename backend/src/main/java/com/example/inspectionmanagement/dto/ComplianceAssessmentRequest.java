package com.example.inspectionmanagement.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ComplianceAssessmentRequest(

        @NotNull Long requirementId,

        @NotNull Long siteId,

        @NotNull Long assignedTo,

        @NotNull LocalDate assessmentDate,

        @NotNull LocalDate dueDate,

        String remarks

) {}