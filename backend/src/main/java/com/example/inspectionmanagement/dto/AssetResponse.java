package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.Asset;
import com.example.inspectionmanagement.enums.AssetStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AssetResponse(
        Long id,
        String assetName,
        String assetCode,
        String category,
        String description,
        String serialNumber,
        String manufacturer,
        String modelNumber,
        Long siteId,
        String siteName,
        Long organizationId,
        String organizationName,
        LocalDate purchaseDate,
        LocalDate installationDate,
        LocalDate warrantyExpiryDate,
        AssetStatus status,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static AssetResponse from(Asset a) {
        return new AssetResponse(
                a.getId(),
                a.getAssetName(),
                a.getAssetCode(),
                a.getCategory(),
                a.getDescription(),
                a.getSerialNumber(),
                a.getManufacturer(),
                a.getModelNumber(),
                a.getSite().getId(),
                a.getSite().getSiteName(),
                a.getSite().getOrganization().getId(),
                a.getSite().getOrganization().getOrganizationName(),
                a.getPurchaseDate(),
                a.getInstallationDate(),
                a.getWarrantyExpiryDate(),
                a.getStatus(),
                a.isActive(),
                a.getCreatedAt(),
                a.getUpdatedAt()
        );
    }
}