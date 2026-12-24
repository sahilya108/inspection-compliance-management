
package com.example.inspectionmanagement.dto;

import java.util.Map;

public record CorrectiveActionAnalyticsResponse(
        long total,
        long open,
        long inProgress,
        long completed,
        long overdue,
        long cancelled,
        long highPriority,
        double averageResolutionDays,
        Map<String, Long> statusBreakdown
) {}
