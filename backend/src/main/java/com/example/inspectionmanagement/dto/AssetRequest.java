package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.enums.AssetStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record AssetRequest(
        @NotBlank String assetName,
        @NotBlank String assetCode,
        String category,
        String description,
        String serialNumber,
        String manufacturer,
        String modelNumber,
        @NotNull Long siteId,
        LocalDate purchaseDate,
        LocalDate installationDate,
        LocalDate warrantyExpiryDate,
        AssetStatus status
) {}