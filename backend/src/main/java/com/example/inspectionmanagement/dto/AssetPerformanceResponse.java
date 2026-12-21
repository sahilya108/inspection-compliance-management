package com.example.inspectionmanagement.dto;

public record AssetPerformanceResponse(
        Long assetId,
        String assetName,
        String assetCode,
        Long siteId,
        String siteName,
        long totalInspections,
        long passResults,
        long failResults,
        double compliancePercentage
) {}
