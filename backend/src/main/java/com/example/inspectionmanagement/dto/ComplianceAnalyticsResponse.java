
package com.example.inspectionmanagement.dto;

import java.util.Map;

public record ComplianceAnalyticsResponse(
        long total,
        long compliant,
        long nonCompliant,
        long pending,
        long underReview,
        long notApplicable,
        long overdue,
        double compliancePercentage,
        Map<String, Long> statusBreakdown
) {}
