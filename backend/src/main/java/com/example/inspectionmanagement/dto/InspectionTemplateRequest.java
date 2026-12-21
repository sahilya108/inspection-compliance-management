package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.InspectionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record InspectionTemplateRequest(
        @NotBlank @Size(max = 150) String templateName,
        @NotBlank @Size(max = 50) String templateCode,
        String description,
        String category,
        InspectionType inspectionType
) {}