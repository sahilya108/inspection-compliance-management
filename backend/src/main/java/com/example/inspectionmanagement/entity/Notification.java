package com.example.inspectionmanagement.entity;

import com.example.inspectionmanagement.enums.NotificationPriority;
import com.example.inspectionmanagement.enums.NotificationType;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "notifications",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_notification_dedupe_key",
                        columnNames = "dedupe_key"
                )
        },
        indexes = {
                @Index(name = "idx_notification_recipient", columnList = "recipient_id"),
                @Index(name = "idx_notification_read", columnList = "is_read"),
                @Index(name = "idx_notification_created", columnList = "created_at")
        }
)
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private NotificationType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private NotificationPriority priority;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column(name = "reference_module", length = 50)
    private String referenceModule;

    @Column(name = "reference_id")
    private Long referenceId;

    @Column(name = "dedupe_key", nullable = false, length = 255)
    private String dedupeKey;

    @Column(name = "is_read", nullable = false)
    private boolean read = false;

    private LocalDateTime readAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }

    public User getRecipient() { return recipient; }
    public void setRecipient(User value) { recipient = value; }

    public NotificationType getType() { return type; }
    public void setType(NotificationType value) { type = value; }

    public NotificationPriority getPriority() { return priority; }
    public void setPriority(NotificationPriority value) { priority = value; }

    public String getTitle() { return title; }
    public void setTitle(String value) { title = value; }

    public String getMessage() { return message; }
    public void setMessage(String value) { message = value; }

    public String getReferenceModule() { return referenceModule; }
    public void setReferenceModule(String value) { referenceModule = value; }

    public Long getReferenceId() { return referenceId; }
    public void setReferenceId(Long value) { referenceId = value; }

    public String getDedupeKey() { return dedupeKey; }
    public void setDedupeKey(String value) { dedupeKey = value; }

    public boolean isRead() { return read; }

    public void setRead(boolean value) {
        read = value;
        readAt = value ? LocalDateTime.now() : null;
    }

    public LocalDateTime getReadAt() { return readAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}