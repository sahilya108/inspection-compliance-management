package com.example.inspectionmanagement.dto;

import jakarta.validation.constraints.NotBlank;

public record AssignmentDecisionRequest(
        @NotBlank String remarks
) {}