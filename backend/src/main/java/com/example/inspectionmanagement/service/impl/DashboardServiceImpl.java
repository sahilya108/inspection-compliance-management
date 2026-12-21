package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.Asset;
import com.example.inspectionmanagement.entity.Site;
import com.example.inspectionmanagement.enums.*;
import com.example.inspectionmanagement.exception.ResourceNotFoundException;
import com.example.inspectionmanagement.repository.*;
import com.example.inspectionmanagement.service.DashboardService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {
    private final OrganizationRepository organizations;
    private final SiteRepository sites;
    private final AssetRepository assets;
    private final InspectionRepository inspections;
    private final InspectionResultRepository results;
    private final CorrectiveActionRepository actions;

    public DashboardServiceImpl(OrganizationRepository organizations, SiteRepository sites,
            AssetRepository assets, InspectionRepository inspections,
            InspectionResultRepository results, CorrectiveActionRepository actions) {
        this.organizations = organizations;
        this.sites = sites;
        this.assets = assets;
        this.inspections = inspections;
        this.results = results;
        this.actions = actions;
    }

    private double percentage(long pass, long fail) {
        long denominator = pass + fail;
        return denominator == 0 ? 0.0 : Math.round((pass * 10000.0) / denominator) / 100.0;
    }

    @Override
    public DashboardSummaryResponse getSummary() {
        long pass = results.countByResultStatus(InspectionResultStatus.PASS);
        long fail = results.countByResultStatus(InspectionResultStatus.FAIL);
        return new DashboardSummaryResponse(
                organizations.count(), sites.count(), assets.count(), inspections.count(),
                inspections.countByStatus(InspectionStatus.SCHEDULED),
                inspections.countByStatus(InspectionStatus.IN_PROGRESS),
                inspections.countByStatus(InspectionStatus.COMPLETED),
                inspections.countByStatus(InspectionStatus.CANCELLED),
                pass, fail, results.countByResultStatus(InspectionResultStatus.NOT_APPLICABLE),
                actions.countByStatus(CorrectiveActionStatus.OPEN),
                actions.countByStatus(CorrectiveActionStatus.IN_PROGRESS),
                actions.countByStatus(CorrectiveActionStatus.OVERDUE),
                actions.countByStatus(CorrectiveActionStatus.COMPLETED),
                percentage(pass, fail));
    }

    @Override
    public InspectionStatisticsResponse getInspectionStatistics() {
        long pass = results.countByResultStatus(InspectionResultStatus.PASS);
        long fail = results.countByResultStatus(InspectionResultStatus.FAIL);
        return new InspectionStatisticsResponse(inspections.count(),
                inspections.countByStatus(InspectionStatus.SCHEDULED),
                inspections.countByStatus(InspectionStatus.IN_PROGRESS),
                inspections.countByStatus(InspectionStatus.COMPLETED),
                inspections.countByStatus(InspectionStatus.CANCELLED),
                pass, fail, results.countByResultStatus(InspectionResultStatus.NOT_APPLICABLE),
                percentage(pass, fail));
    }

    @Override
    public ComplianceResponse getCompliance() {
        long pass = results.countByResultStatus(InspectionResultStatus.PASS);
        long fail = results.countByResultStatus(InspectionResultStatus.FAIL);
        long na = results.countByResultStatus(InspectionResultStatus.NOT_APPLICABLE);
        return new ComplianceResponse(pass, fail, na, percentage(pass, fail));
    }

    @Override
    public List<SitePerformanceResponse> getSitePerformance() {
        return sites.findAll().stream().map(site -> {
            long pass = results.countByInspectionSiteIdAndResultStatus(
                    site.getId(), InspectionResultStatus.PASS);
            long fail = results.countByInspectionSiteIdAndResultStatus(
                    site.getId(), InspectionResultStatus.FAIL);
            long completed = inspections.findBySiteId(site.getId()).stream()
                    .filter(i -> i.getStatus() == InspectionStatus.COMPLETED).count();
            return new SitePerformanceResponse(site.getId(), site.getSiteName(),
                    inspections.countBySiteId(site.getId()), completed, fail, pass,
                    percentage(pass, fail));
        }).toList();
    }

    @Override
    public List<AssetPerformanceResponse> getAssetPerformance() {
        return assets.findAll().stream().map(asset -> {
            long pass = results.countByInspectionAssetIdAndResultStatus(
                    asset.getId(), InspectionResultStatus.PASS);
            long fail = results.countByInspectionAssetIdAndResultStatus(
                    asset.getId(), InspectionResultStatus.FAIL);
            Site site = asset.getSite();
            return new AssetPerformanceResponse(asset.getId(), asset.getAssetName(),
                    asset.getAssetCode(), site.getId(), site.getSiteName(),
                    inspections.countByAssetId(asset.getId()), pass, fail,
                    percentage(pass, fail));
        }).toList();
    }
}



