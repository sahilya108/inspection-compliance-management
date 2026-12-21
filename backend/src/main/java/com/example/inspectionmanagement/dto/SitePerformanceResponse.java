package com.example.inspectionmanagement.dto;

public record SitePerformanceResponse(
        Long siteId,
        String siteName,
        long totalInspections,
        long completedInspections,
        long failedResults,
        long passResults,
        double compliancePercentage
) {}
