package com.example.inspectionmanagement.controller;

import com.example.inspectionmanagement.dto.AuditLogResponse;
import com.example.inspectionmanagement.service.AuditLogService;

import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogService auditLogService;

    public AuditLogController(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @GetMapping
    public Page<AuditLogResponse> getAuditLogs(

            @RequestParam(required = false)
            String actorEmail,

            @RequestParam(required = false)
            String module,

            @RequestParam(required = false)
            String action,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate toDate,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size
    ) {

        return auditLogService.search(
                actorEmail,
                module,
                action,
                fromDate,
                toDate,
                page,
                size
        ).map(AuditLogResponse::from);
    }
}