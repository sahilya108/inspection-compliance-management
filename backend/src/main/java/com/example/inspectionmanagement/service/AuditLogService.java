package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.entity.AuditLog;
import com.example.inspectionmanagement.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class AuditLogService {

    private final AuditLogRepository repository;

    public AuditLogService(AuditLogRepository repository) {
        this.repository = repository;
    }

    public void record(AuditLog log) {
        repository.save(log);
    }

    public Page<AuditLog> search(
            String actorEmail,
            String module,
            String action,
            LocalDate fromDate,
            LocalDate toDate,
            int page,
            int size
    ) {

        if (page < 0) {
            throw new IllegalArgumentException(
                    "Page cannot be negative");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

        if (fromDate != null && toDate != null
                && toDate.isBefore(fromDate)) {
            throw new IllegalArgumentException(
                    "To date cannot be before from date");
        }

        LocalDateTime from = fromDate == null
                ? null : fromDate.atStartOfDay();

        LocalDateTime toExclusive = toDate == null
                ? null : toDate.plusDays(1).atStartOfDay();

        return repository.search(
                blankToNull(actorEmail),
                blankToNull(module),
                blankToNull(action),
                from,
                toExclusive,
                PageRequest.of(
                        page,
                        size,
                        Sort.by(Sort.Direction.DESC, "createdAt")
                )
        );
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank()
                ? null : value.trim();
    }
}