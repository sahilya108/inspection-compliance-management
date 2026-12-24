package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;

import java.util.List;

public interface RecurringScheduleService {

    RecurringScheduleResponse create(RecurringScheduleRequest request);

    List<RecurringScheduleResponse> getAll();

    RecurringScheduleResponse getById(Long id);

    RecurringScheduleResponse updateStatus(
            Long id,
            RecurringScheduleStatusRequest request
    );

    void delete(Long id);

    void generateDueSchedules();
}