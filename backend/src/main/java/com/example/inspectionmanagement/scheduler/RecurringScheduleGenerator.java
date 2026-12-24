package com.example.inspectionmanagement.scheduler;

import com.example.inspectionmanagement.service.RecurringScheduleService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RecurringScheduleGenerator {

    private final RecurringScheduleService service;

    public RecurringScheduleGenerator(
            RecurringScheduleService service) {
        this.service = service;
    }

    @Scheduled(cron = "${app.recurring-schedules.cron:0 5 1 * * *}")
    public void generateSchedules() {
        service.generateDueSchedules();
    }
}