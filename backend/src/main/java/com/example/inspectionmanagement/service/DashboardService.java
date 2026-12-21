package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;
import java.util.List;

public interface DashboardService {
    DashboardSummaryResponse getSummary();
    InspectionStatisticsResponse getInspectionStatistics();
    ComplianceResponse getCompliance();
    List<SitePerformanceResponse> getSitePerformance();
    List<AssetPerformanceResponse> getAssetPerformance();
}
