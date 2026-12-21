package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.InspectionTemplate;
import com.example.inspectionmanagement.entity.InspectionType;

import java.time.LocalDateTime;

public record InspectionTemplateResponse(
        Long id,
        String templateName,
        String templateCode,
        String description,
        String category,
        InspectionType inspectionType,
        boolean active,
        LocalDateTime createdAt
) {
    public static InspectionTemplateResponse from(InspectionTemplate t) {
        return new InspectionTemplateResponse(
                t.getId(),
                t.getTemplateName(),
                t.getTemplateCode(),
                t.getDescription(),
                t.getCategory(),
                t.getInspectionType(),
                t.isActive(),
                t.getCreatedAt()
        );
    }
}