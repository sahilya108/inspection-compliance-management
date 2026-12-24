package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.ApprovalRequest;
import com.example.inspectionmanagement.enums.*;
import java.time.LocalDateTime;

public record ApprovalResponse(
        Long id,
        ApprovalModule module,
        Long referenceId,
        Long submittedById,
        String submittedByName,
        Long reviewedById,
        String reviewedByName,
        ApprovalStatus status,
        String submissionRemarks,
        String reviewRemarks,
        LocalDateTime submittedAt,
        LocalDateTime reviewedAt,
        int revisionNumber
) {
    public static ApprovalResponse from(ApprovalRequest a) {
        return new ApprovalResponse(
                a.getId(),
                a.getModule(),
                a.getReferenceId(),
                a.getSubmittedBy().getId(),
                a.getSubmittedBy().getFullName(),
                a.getReviewedBy() == null ? null : a.getReviewedBy().getId(),
                a.getReviewedBy() == null ? null : a.getReviewedBy().getFullName(),
                a.getStatus(),
                a.getSubmissionRemarks(),
                a.getReviewRemarks(),
                a.getSubmittedAt(),
                a.getReviewedAt(),
                a.getRevisionNumber()
        );
    }
}