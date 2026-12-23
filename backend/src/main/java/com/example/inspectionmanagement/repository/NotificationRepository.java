package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.Notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientIdOrderByCreatedAtDesc(Long userId);

    List<Notification> findByRecipientIdAndReadFalseOrderByCreatedAtDesc(
            Long userId);

    long countByRecipientIdAndReadFalse(Long userId);

    boolean existsByDedupeKey(String dedupeKey);

    void deleteByRecipientIdAndReadTrue(Long userId);
}