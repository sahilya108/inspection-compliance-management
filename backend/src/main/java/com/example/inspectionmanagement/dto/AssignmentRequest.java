package com.example.inspectionmanagement.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record AssignmentRequest(
        @NotNull Long inspectorId,
        @NotNull LocalDate dueDate
) {}