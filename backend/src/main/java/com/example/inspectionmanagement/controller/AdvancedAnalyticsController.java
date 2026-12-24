
package com.example.inspectionmanagement.controller;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.service.AdvancedAnalyticsService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/reports/analytics")
public class AdvancedAnalyticsController {

    private final AdvancedAnalyticsService service;

    public AdvancedAnalyticsController(
            AdvancedAnalyticsService service) {
        this.service = service;
    }

    @GetMapping("/inspections")
    public ResponseEntity<InspectionAnalyticsResponse> inspections(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,

            @RequestParam(required = false) Long organizationId,
            @RequestParam(required = false) Long siteId,
            @RequestParam(required = false) String inspectionType,
            @RequestParam(required = false) String status) {

        return ResponseEntity.ok(
                service.getInspectionAnalytics(
                        fromDate, toDate, organizationId,
                        siteId, inspectionType, status));
    }

    @GetMapping("/compliance")
    public ResponseEntity<ComplianceAnalyticsResponse> compliance(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,

            @RequestParam(required = false) Long organizationId,
            @RequestParam(required = false) Long siteId,
            @RequestParam(required = false) String status) {

        return ResponseEntity.ok(
                service.getComplianceAnalytics(
                        fromDate, toDate, organizationId,
                        siteId, status));
    }

    @GetMapping("/corrective-actions")
    public ResponseEntity<CorrectiveActionAnalyticsResponse> correctiveActions(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,

            @RequestParam(required = false) Long organizationId,
            @RequestParam(required = false) Long siteId,
            @RequestParam(required = false) String inspectionType,
            @RequestParam(required = false) String status) {

        return ResponseEntity.ok(
                service.getCorrectiveActionAnalytics(
                        fromDate, toDate, organizationId,
                        siteId, inspectionType, status));
    }

    @GetMapping("/{reportType}/csv")
    public ResponseEntity<byte[]> exportCsv(
            @PathVariable String reportType,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,

            @RequestParam(required = false) Long organizationId,
            @RequestParam(required = false) Long siteId,
            @RequestParam(required = false) String inspectionType,
            @RequestParam(required = false) String status) {

        byte[] csv = service.exportCsv(
                reportType, fromDate, toDate,
                organizationId, siteId, inspectionType, status);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("text/csv"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                reportType.toLowerCase() + "-analytics.csv\"")
                .contentLength(csv.length)
                .body(csv);
    }
}
