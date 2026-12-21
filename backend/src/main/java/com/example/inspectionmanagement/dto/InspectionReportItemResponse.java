package com.example.inspectionmanagement.dto;

public record InspectionReportItemResponse(
        Long resultId,
        Long questionId,
        String question,
        String category,
        boolean required,
        String result,
        String remarks,
        String evidenceReference
) {}
