package com.example.inspectionmanagement.dto;

import jakarta.validation.constraints.NotNull;

public record RecurringScheduleStatusRequest(
        @NotNull Boolean active
) {}