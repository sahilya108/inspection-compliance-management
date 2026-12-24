package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.enums.ApprovalModule;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ApprovalSubmitRequest(

        @NotNull
        ApprovalModule module,

        @NotNull
        Long referenceId,

        @Size(max = 2000)
        String remarks

) {}