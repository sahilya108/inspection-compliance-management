
package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;

import java.time.LocalDate;

public interface AdvancedAnalyticsService {

    InspectionAnalyticsResponse getInspectionAnalytics(
            LocalDate fromDate,
            LocalDate toDate,
            Long organizationId,
            Long siteId,
            String inspectionType,
            String status
    );

    ComplianceAnalyticsResponse getComplianceAnalytics(
            LocalDate fromDate,
            LocalDate toDate,
            Long organizationId,
            Long siteId,
            String status
    );

    CorrectiveActionAnalyticsResponse getCorrectiveActionAnalytics(
            LocalDate fromDate,
            LocalDate toDate,
            Long organizationId,
            Long siteId,
            String inspectionType,
            String status
    );

    byte[] exportCsv(
            String reportType,
            LocalDate fromDate,
            LocalDate toDate,
            Long organizationId,
            Long siteId,
            String inspectionType,
            String status
    );
}
