package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.AuditLog;
import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
        String actorEmail,
        String action,
        String module,
        String httpMethod,
        String endpoint,
        Integer statusCode,
        String ipAddress,
        LocalDateTime createdAt
) {
    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getActorEmail(),
                log.getAction(),
                log.getModule(),
                log.getHttpMethod(),
                log.getEndpoint(),
                log.getStatusCode(),
                log.getIpAddress(),
                log.getCreatedAt()
        );
    }
}