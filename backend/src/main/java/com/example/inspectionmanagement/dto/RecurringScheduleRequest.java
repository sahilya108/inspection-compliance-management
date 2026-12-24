package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.enums.RecurrenceFrequency;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record RecurringScheduleRequest(

        @NotBlank
        @Size(max = 150)
        String scheduleName,

        @NotBlank
        String scheduleType,

        Long templateId,

        Long requirementId,

        @NotNull
        Long siteId,

        Long assetId,

        @NotNull
        Long assignedUserId,

        @NotNull
        RecurrenceFrequency frequency,

        @NotNull
        LocalDate startDate,

        LocalDate endDate,

        @Min(1)
        @Max(365)
        Integer dueDaysAfter

) {}