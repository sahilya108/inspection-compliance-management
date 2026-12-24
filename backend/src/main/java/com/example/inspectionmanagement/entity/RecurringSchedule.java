package com.example.inspectionmanagement.entity;

import com.example.inspectionmanagement.enums.RecurrenceFrequency;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "recurring_schedules",
        indexes = {
                @Index(name = "idx_recurring_due",
                        columnList = "active, next_run_date")
        }
)
public class RecurringSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 30)
    private String scheduleType;

    @Column(nullable = false, length = 150)
    private String scheduleName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_id")
    private InspectionTemplate template;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requirement_id")
    private ComplianceRequirement requirement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "site_id", nullable = false)
    private Site site;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id")
    private Asset asset;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_user_id")
    private User assignedUser;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RecurrenceFrequency frequency;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate nextRunDate;

    private LocalDate endDate;

    @Column(nullable = false)
    private int dueDaysAfter = 7;

    @Column(nullable = false)
    private boolean active = true;

    private LocalDate lastGeneratedDate;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }

    public String getScheduleType() { return scheduleType; }
    public void setScheduleType(String value) { scheduleType = value; }

    public String getScheduleName() { return scheduleName; }
    public void setScheduleName(String value) { scheduleName = value; }

    public InspectionTemplate getTemplate() { return template; }
    public void setTemplate(InspectionTemplate value) { template = value; }

    public ComplianceRequirement getRequirement() { return requirement; }
    public void setRequirement(ComplianceRequirement value) { requirement = value; }

    public Site getSite() { return site; }
    public void setSite(Site value) { site = value; }

    public Asset getAsset() { return asset; }
    public void setAsset(Asset value) { asset = value; }

    public User getAssignedUser() { return assignedUser; }
    public void setAssignedUser(User value) { assignedUser = value; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User value) { createdBy = value; }

    public RecurrenceFrequency getFrequency() { return frequency; }
    public void setFrequency(RecurrenceFrequency value) { frequency = value; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate value) { startDate = value; }

    public LocalDate getNextRunDate() { return nextRunDate; }
    public void setNextRunDate(LocalDate value) { nextRunDate = value; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate value) { endDate = value; }

    public int getDueDaysAfter() { return dueDaysAfter; }
    public void setDueDaysAfter(int value) { dueDaysAfter = value; }

    public boolean isActive() { return active; }
    public void setActive(boolean value) { active = value; }

    public LocalDate getLastGeneratedDate() { return lastGeneratedDate; }
    public void setLastGeneratedDate(LocalDate value) { lastGeneratedDate = value; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}