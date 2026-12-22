package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.QuestionRiskLevel;
import com.example.inspectionmanagement.enums.ComplianceFrequency;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ComplianceRequirementRequest(

        @NotBlank
        @Size(max = 50)
        String requirementCode,

        @NotBlank
        @Size(max = 200)
        String requirementTitle,

        String description,

        String category,

        String regulatoryReference,

        @NotNull
        QuestionRiskLevel riskLevel,

        @NotNull
        ComplianceFrequency frequency

) {}