
package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.MasterDataItem;

import java.time.LocalDateTime;

public record MasterDataResponse(
        Long id,
        String category,
        String code,
        String label,
        String description,
        boolean active,
        int displayOrder,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static MasterDataResponse from(MasterDataItem item) {
        return new MasterDataResponse(
                item.getId(),
                item.getCategory(),
                item.getCode(),
                item.getLabel(),
                item.getDescription(),
                item.isActive(),
                item.getDisplayOrder(),
                item.getCreatedAt(),
                item.getUpdatedAt()
        );
    }
}
