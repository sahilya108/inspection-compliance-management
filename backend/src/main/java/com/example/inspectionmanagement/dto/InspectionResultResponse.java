package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.InspectionResult;
import com.example.inspectionmanagement.enums.InspectionResultStatus;
import java.time.LocalDateTime;

public record InspectionResultResponse(
        Long id,
        Long inspectionId,
        Long questionId,
        String questionText,
        InspectionResultStatus resultStatus,
        String responseValue,
        String remarks,
        String evidenceReference,
        LocalDateTime createdAt
) {
    public static InspectionResultResponse from(InspectionResult r) {
        return new InspectionResultResponse(
                r.getId(),
                r.getInspection().getId(),
                r.getQuestion().getId(),
                r.getQuestion().getQuestionText(),
                r.getResultStatus(),
                r.getResponseValue(),
                r.getRemarks(),
                r.getEvidenceReference(),
                r.getCreatedAt()
        );
    }
}