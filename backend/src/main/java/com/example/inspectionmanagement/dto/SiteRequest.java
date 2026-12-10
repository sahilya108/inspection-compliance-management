package com.example.inspectionmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SiteRequest(
        @NotBlank String siteName,
        @NotBlank String siteCode,
        @NotNull Long organizationId,
        String address,
        String city,
        String state,
        String country,
        String postalCode,
        String siteManagerName,
        String contactNumber
) {}