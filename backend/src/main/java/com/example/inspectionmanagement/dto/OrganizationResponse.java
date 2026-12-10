package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.Organization;
import java.time.LocalDateTime;

public record OrganizationResponse(
        Long id,
        String organizationName,
        String organizationCode,
        String email,
        String phone,
        String address,
        String description,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static OrganizationResponse from(Organization o) {
        return new OrganizationResponse(
                o.getId(),
                o.getOrganizationName(),
                o.getOrganizationCode(),
                o.getEmail(),
                o.getPhone(),
                o.getAddress(),
                o.getDescription(),
                o.isActive(),
                o.getCreatedAt(),
                o.getUpdatedAt()
        );
    }
}