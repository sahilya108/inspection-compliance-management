
package com.example.inspectionmanagement.dto;

import jakarta.validation.constraints.*;

public record MasterDataRequest(

        @NotBlank
        @Pattern(regexp = "[A-Z][A-Z0-9_]{1,79}")
        String category,

        @NotBlank
        @Pattern(regexp = "[A-Z][A-Z0-9_]{1,79}")
        String code,

        @NotBlank
        @Size(max = 150)
        String label,

        @Size(max = 500)
        String description,

        @Min(0)
        int displayOrder

) {}
