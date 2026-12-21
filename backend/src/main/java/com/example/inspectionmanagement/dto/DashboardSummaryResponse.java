package com.example.inspectionmanagement.dto;

public record DashboardSummaryResponse(
        long totalOrganizations,
        long totalSites,
        long totalAssets,
        long totalInspections,
        long scheduledInspections,
        long inProgressInspections,
        long completedInspections,
        long cancelledInspections,
        long passedResults,
        long failedResults,
        long notApplicableResults,
        long openCorrectiveActions,
        long inProgressCorrectiveActions,
        long overdueCorrectiveActions,
        long completedCorrectiveActions,
        double compliancePercentage
) {}
