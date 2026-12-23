package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.NotificationResponse;
import com.example.inspectionmanagement.enums.NotificationPriority;
import com.example.inspectionmanagement.enums.NotificationType;

import java.util.List;

public interface NotificationService {

    void createNotification(
            Long recipientId,
            NotificationType type,
            NotificationPriority priority,
            String title,
            String message,
            String referenceModule,
            Long referenceId,
            String dedupeKey
    );

    List<NotificationResponse> getMyNotifications();

    List<NotificationResponse> getUnreadNotifications();

    long getUnreadCount();

    void markAsRead(Long id);

    void markAllAsRead();

    void deleteNotification(Long id);

    void deleteReadNotifications();
}