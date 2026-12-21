package com.example.inspectionmanagement.dto;

public record ComplianceResponse(
        long passCount,
        long failCount,
        long notApplicableCount,
        double compliancePercentage
) {}
