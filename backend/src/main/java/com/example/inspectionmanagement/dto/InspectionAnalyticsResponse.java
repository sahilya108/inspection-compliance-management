
package com.example.inspectionmanagement.dto;

import java.util.Map;

public record InspectionAnalyticsResponse(
        long total,
        long scheduled,
        long inProgress,
        long completed,
        long cancelled,
        long passCount,
        long failCount,
        long notApplicableCount,
        double passPercentage,
        Map<String, Long> inspectionTypeBreakdown,
        Map<String, Long> inspectorPerformance,
        Map<String, Long> monthlyTrend
) {}
