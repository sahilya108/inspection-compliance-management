package com.example.inspectionmanagement.dto;

import jakarta.validation.constraints.NotNull;

public record ComplianceReviewRequest(

        @NotNull Long reviewerId,

        String reviewRemarks

) {}