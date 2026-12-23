package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.Notification;
import com.example.inspectionmanagement.enums.NotificationPriority;
import com.example.inspectionmanagement.enums.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        NotificationType type,
        NotificationPriority priority,
        String title,
        String message,
        String referenceModule,
        Long referenceId,
        boolean read,
        LocalDateTime readAt,
        LocalDateTime createdAt
) {

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getType(),
                n.getPriority(),
                n.getTitle(),
                n.getMessage(),
                n.getReferenceModule(),
                n.getReferenceId(),
                n.isRead(),
                n.getReadAt(),
                n.getCreatedAt()
        );
    }
}