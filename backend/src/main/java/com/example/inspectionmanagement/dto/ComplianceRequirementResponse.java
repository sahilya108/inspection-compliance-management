package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.ComplianceRequirement;
import com.example.inspectionmanagement.entity.QuestionRiskLevel;
import com.example.inspectionmanagement.enums.ComplianceFrequency;

import java.time.LocalDateTime;

public record ComplianceRequirementResponse(

        Long id,
        String requirementCode,
        String requirementTitle,
        String description,
        String category,
        String regulatoryReference,
        QuestionRiskLevel riskLevel,
        ComplianceFrequency frequency,
        boolean active,
        LocalDateTime createdAt

) {
    public static ComplianceRequirementResponse from(
            ComplianceRequirement r) {

        return new ComplianceRequirementResponse(
                r.getId(),
                r.getRequirementCode(),
                r.getRequirementTitle(),
                r.getDescription(),
                r.getCategory(),
                r.getRegulatoryReference(),
                r.getRiskLevel(),
                r.getFrequency(),
                r.isActive(),
                r.getCreatedAt()
        );
    }
}