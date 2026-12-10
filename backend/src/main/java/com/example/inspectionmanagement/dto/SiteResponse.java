package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.Site;
import java.time.LocalDateTime;

public record SiteResponse(
        Long id,
        String siteName,
        String siteCode,
        Long organizationId,
        String organizationName,
        String address,
        String city,
        String state,
        String country,
        String postalCode,
        String siteManagerName,
        String contactNumber,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static SiteResponse from(Site s) {
        return new SiteResponse(
                s.getId(),
                s.getSiteName(),
                s.getSiteCode(),
                s.getOrganization().getId(),
                s.getOrganization().getOrganizationName(),
                s.getAddress(),
                s.getCity(),
                s.getState(),
                s.getCountry(),
                s.getPostalCode(),
                s.getSiteManagerName(),
                s.getContactNumber(),
                s.isActive(),
                s.getCreatedAt(),
                s.getUpdatedAt()
        );
    }
}