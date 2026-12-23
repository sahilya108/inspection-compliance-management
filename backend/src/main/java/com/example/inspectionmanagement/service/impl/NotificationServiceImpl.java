package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.NotificationResponse;
import com.example.inspectionmanagement.entity.Notification;
import com.example.inspectionmanagement.entity.User;
import com.example.inspectionmanagement.enums.*;
import com.example.inspectionmanagement.exception.ResourceNotFoundException;
import com.example.inspectionmanagement.repository.NotificationRepository;
import com.example.inspectionmanagement.repository.UserRepository;
import com.example.inspectionmanagement.service.NotificationService;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            UserRepository userRepository) {

        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void createNotification(
            Long recipientId,
            NotificationType type,
            NotificationPriority priority,
            String title,
            String message,
            String referenceModule,
            Long referenceId,
            String dedupeKey) {

        if (notificationRepository.existsByDedupeKey(dedupeKey)) {
            return;
        }

        User recipient = userRepository.findById(recipientId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Notification recipient not found"));

        if (!recipient.isActive()) {
            return;
        }

        Notification n = new Notification();

        n.setRecipient(recipient);
        n.setType(type);
        n.setPriority(priority);
        n.setTitle(title);
        n.setMessage(message);
        n.setReferenceModule(referenceModule);
        n.setReferenceId(referenceId);
        n.setDedupeKey(dedupeKey);

        notificationRepository.save(n);
    }

    private User getCurrentUser() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getMyNotifications() {

        return notificationRepository
                .findByRecipientIdOrderByCreatedAtDesc(getCurrentUser().getId())
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotifications() {

        return notificationRepository
                .findByRecipientIdAndReadFalseOrderByCreatedAtDesc(
                        getCurrentUser().getId())
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long getUnreadCount() {
        return notificationRepository
                .countByRecipientIdAndReadFalse(getCurrentUser().getId());
    }

    @Override
    public void markAsRead(Long id) {

        User user = getCurrentUser();

        Notification n = notificationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Notification not found"));

        if (!n.getRecipient().getId().equals(user.getId())) {
            throw new IllegalArgumentException(
                    "You cannot modify another user's notification");
        }

        n.setRead(true);
    }

    @Override
    public void markAllAsRead() {

        notificationRepository
                .findByRecipientIdAndReadFalseOrderByCreatedAtDesc(
                        getCurrentUser().getId())
                .forEach(n -> n.setRead(true));
    }

    @Override
    public void deleteNotification(Long id) {

        User user = getCurrentUser();

        Notification n = notificationRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Notification not found"));

        if (!n.getRecipient().getId().equals(user.getId())) {
            throw new IllegalArgumentException(
                    "You cannot delete another user's notification");
        }

        notificationRepository.delete(n);
    }

    @Override
    public void deleteReadNotifications() {
        notificationRepository.deleteByRecipientIdAndReadTrue(
                getCurrentUser().getId());
    }
}