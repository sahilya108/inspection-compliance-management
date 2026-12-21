package com.example.inspectionmanagement.dto;

import java.time.LocalDate;
import java.util.List;

public record InspectionReportResponse(
        Long inspectionId,
        String inspectionCode,
        String status,
        String priority,
        LocalDate scheduledDate,
        LocalDate completedDate,
        String templateName,
        String organizationName,
        String siteName,
        String assetName,
        String inspectorName,
        String remarks,
        long passCount,
        long failCount,
        long notApplicableCount,
        double compliancePercentage,
        List<InspectionReportItemResponse> items,
        List<CorrectiveActionReportItemResponse> correctiveActions
) {}
