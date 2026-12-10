package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.enums.AssetStatus;
import jakarta.validation.constraints.NotNull;

public record AssetStatusRequest(
        @NotNull AssetStatus status
) {}