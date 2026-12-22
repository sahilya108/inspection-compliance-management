package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.Inspection;
import com.example.inspectionmanagement.enums.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record InspectionResponse(
        Long id,
        String inspectionCode,
        Long templateId,
        String templateName,
        Long siteId,
        String siteName,
        Long assetId,
        String assetName,
        Long inspectorId,
        String inspectorName,
        LocalDate scheduledDate,
        LocalDate dueDate,
        LocalDate completedDate,
        InspectionStatus status,
        InspectionPriority priority,
        AssignmentStatus assignmentStatus,
        Long assignedById,
        String assignedByName,
        boolean overdue,
        String remarks,
        LocalDateTime createdAt
) {
    public static InspectionResponse from(Inspection i) {

        boolean overdue =
                i.getDueDate() != null
                        && i.getDueDate().isBefore(LocalDate.now())
                        && i.getStatus() != InspectionStatus.COMPLETED
                        && i.getStatus() != InspectionStatus.CANCELLED;

        return new InspectionResponse(
                i.getId(),
                i.getInspectionCode(),
                i.getTemplate().getId(),
                i.getTemplate().getTemplateName(),
                i.getSite().getId(),
                i.getSite().getSiteName(),
                i.getAsset() == null ? null : i.getAsset().getId(),
                i.getAsset() == null ? null : i.getAsset().getAssetName(),
                i.getInspector().getId(),
                i.getInspector().getFullName(),
                i.getScheduledDate(),
                i.getDueDate(),
                i.getCompletedDate(),
                i.getStatus(),
                i.getPriority(),
                i.getAssignmentStatus(),
                i.getAssignedBy() == null ? null : i.getAssignedBy().getId(),
                i.getAssignedBy() == null ? null : i.getAssignedBy().getFullName(),
                overdue,
                i.getRemarks(),
                i.getCreatedAt()
        );
    }
}