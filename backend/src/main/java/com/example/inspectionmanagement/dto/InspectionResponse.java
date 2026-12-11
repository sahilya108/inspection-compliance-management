package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.Inspection;
import com.example.inspectionmanagement.enums.InspectionPriority;
import com.example.inspectionmanagement.enums.InspectionStatus;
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
        LocalDate completedDate,
        InspectionStatus status,
        InspectionPriority priority,
        String remarks,
        LocalDateTime createdAt
) {
    public static InspectionResponse from(Inspection i) {
        return new InspectionResponse(
                i.getId(), i.getInspectionCode(),
                i.getTemplate().getId(), i.getTemplate().getTemplateName(),
                i.getSite().getId(), i.getSite().getSiteName(),
                i.getAsset() == null ? null : i.getAsset().getId(),
                i.getAsset() == null ? null : i.getAsset().getAssetName(),
                i.getInspector().getId(), i.getInspector().getFullName(),
                i.getScheduledDate(), i.getCompletedDate(),
                i.getStatus(), i.getPriority(), i.getRemarks(),
                i.getCreatedAt()
        );
    }
}