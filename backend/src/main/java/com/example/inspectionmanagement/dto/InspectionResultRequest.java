package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.enums.InspectionResultStatus;
import jakarta.validation.constraints.NotNull;

public record InspectionResultRequest(
        @NotNull Long questionId,
        @NotNull InspectionResultStatus resultStatus,
        String remarks,
        String evidenceReference
) {}