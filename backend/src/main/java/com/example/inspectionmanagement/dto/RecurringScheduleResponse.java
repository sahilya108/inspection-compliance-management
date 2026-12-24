package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.RecurringSchedule;
import com.example.inspectionmanagement.enums.RecurrenceFrequency;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record RecurringScheduleResponse(

        Long id,
        String scheduleName,
        String scheduleType,
        Long templateId,
        Long requirementId,
        Long siteId,
        Long assignedUserId,
        RecurrenceFrequency frequency,
        LocalDate startDate,
        LocalDate nextRunDate,
        LocalDate endDate,
        int dueDaysAfter,
        boolean active,
        LocalDate lastGeneratedDate,
        LocalDateTime createdAt

) {
    public static RecurringScheduleResponse from(RecurringSchedule s) {

        return new RecurringScheduleResponse(
                s.getId(),
                s.getScheduleName(),
                s.getScheduleType(),
                s.getTemplate() == null ? null : s.getTemplate().getId(),
                s.getRequirement() == null ? null : s.getRequirement().getId(),
                s.getSite().getId(),
                s.getAssignedUser().getId(),
                s.getFrequency(),
                s.getStartDate(),
                s.getNextRunDate(),
                s.getEndDate(),
                s.getDueDaysAfter(),
                s.isActive(),
                s.getLastGeneratedDate(),
                s.getCreatedAt()
        );
    }
}