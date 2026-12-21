package com.example.inspectionmanagement.controller;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> summary() {
        return ResponseEntity.ok(service.getSummary());
    }

    @GetMapping("/inspections")
    public ResponseEntity<InspectionStatisticsResponse> inspections() {
        return ResponseEntity.ok(service.getInspectionStatistics());
    }

    @GetMapping("/compliance")
    public ResponseEntity<ComplianceResponse> compliance() {
        return ResponseEntity.ok(service.getCompliance());
    }

    @GetMapping("/sites")
    public ResponseEntity<List<SitePerformanceResponse>> sites() {
        return ResponseEntity.ok(service.getSitePerformance());
    }

    @GetMapping("/assets")
    public ResponseEntity<List<AssetPerformanceResponse>> assets() {
        return ResponseEntity.ok(service.getAssetPerformance());
    }
}
