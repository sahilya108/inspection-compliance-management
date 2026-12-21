package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.InspectionReportResponse;

public interface InspectionReportService {
    InspectionReportResponse getReport(Long inspectionId);
    byte[] generatePdf(Long inspectionId);
}
