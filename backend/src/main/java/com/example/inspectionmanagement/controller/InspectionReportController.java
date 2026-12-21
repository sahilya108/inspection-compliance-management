package com.example.inspectionmanagement.controller;

import com.example.inspectionmanagement.dto.InspectionReportResponse;
import com.example.inspectionmanagement.service.InspectionReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports/inspections")
public class InspectionReportController {
    private final InspectionReportService service;

    public InspectionReportController(InspectionReportService service) {
        this.service = service;
    }

    @GetMapping("/{id}")
    public ResponseEntity<InspectionReportResponse> getReport(@PathVariable Long id) {
        return ResponseEntity.ok(service.getReport(id));
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable Long id) {
        byte[] pdf = service.generatePdf(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=inspection-report-" + id + ".pdf")
                .contentLength(pdf.length)
                .body(pdf);
    }
}
