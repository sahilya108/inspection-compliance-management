package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.ApprovalHistory;
import com.example.inspectionmanagement.enums.ApprovalAction;
import java.time.LocalDateTime;

public record ApprovalHistoryResponse(
        Long id,
        Long approvalRequestId,
        Long actorId,
        String actorName,
        ApprovalAction action,
        String remarks,
        LocalDateTime createdAt
) {
    public static ApprovalHistoryResponse from(ApprovalHistory h) {
        return new ApprovalHistoryResponse(
                h.getId(),
                h.getApprovalRequest().getId(),
                h.getActor().getId(),
                h.getActor().getFullName(),
                h.getAction(),
                h.getRemarks(),
                h.getCreatedAt()
        );
    }
}