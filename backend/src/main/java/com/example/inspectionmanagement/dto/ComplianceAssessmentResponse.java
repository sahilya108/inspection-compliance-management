package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.ComplianceAssessment;
import com.example.inspectionmanagement.enums.ComplianceStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ComplianceAssessmentResponse(

        Long id,
        Long requirementId,
        String requirementTitle,
        Long siteId,
        Long assignedTo,
        ComplianceStatus status,
        LocalDate assessmentDate,
        LocalDate dueDate,
        String remarks,
        String evidenceReference,
        Long reviewedBy,
        LocalDateTime reviewedAt,
        LocalDateTime createdAt

) {
    public static ComplianceAssessmentResponse from(
            ComplianceAssessment a) {

        return new ComplianceAssessmentResponse(
                a.getId(),
                a.getRequirement().getId(),
                a.getRequirement().getRequirementTitle(),
                a.getSite().getId(),
                a.getAssignedTo().getId(),
                a.getStatus(),
                a.getAssessmentDate(),
                a.getDueDate(),
                a.getRemarks(),
                a.getEvidenceReference(),
                a.getReviewedBy() != null
                        ? a.getReviewedBy().getId()
                        : null,
                a.getReviewedAt(),
                a.getCreatedAt()
        );
    }
}