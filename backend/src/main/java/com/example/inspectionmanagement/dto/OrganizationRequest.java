package com.example.inspectionmanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record OrganizationRequest(
        @NotBlank @Size(max = 150) String organizationName,
        @NotBlank @Size(max = 50) String organizationCode,
        @Email String email,
        String phone,
        String address,
        String description
) {}