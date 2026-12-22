package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.enums.ComplianceStatus;
import jakarta.validation.constraints.NotNull;

public record ComplianceStatusRequest(

        @NotNull
        ComplianceStatus status,

        String remarks,

        String evidenceReference

) {}