package com.example.inspectionmanagement.dto;

public record InspectionStatisticsResponse(
        long totalInspections,
        long scheduled,
        long inProgress,
        long completed,
        long cancelled,
        long passResults,
        long failResults,
        long notApplicableResults,
        double compliancePercentage
) {}
