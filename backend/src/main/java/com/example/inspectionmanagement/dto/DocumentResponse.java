package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.enums.DocumentCategory;

import java.time.LocalDateTime;

public record DocumentResponse(
        Long id,
        String title,
        String description,
        DocumentCategory category,
        String originalFileName,
        String contentType,
        Long fileSize,
        Long inspectionId,
        Long siteId,
        Long assetId,
        Long correctiveActionId,
        Long uploadedById,
        String uploadedByName,
        String externalReference,
        LocalDateTime uploadedAt,
        boolean fileAvailable
) {}