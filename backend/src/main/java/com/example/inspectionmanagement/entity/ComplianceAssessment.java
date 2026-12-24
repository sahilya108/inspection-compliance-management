package com.example.inspectionmanagement.entity;

import com.example.inspectionmanagement.enums.ComplianceStatus;
import jakarta.persistence.*;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "compliance_assessments",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_compliance_schedule_occurrence",
                        columnNames = {"recurring_schedule_id", "assessment_date"}
                )
        }
)
public class ComplianceAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requirement_id", nullable = false)
    private ComplianceRequirement requirement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "site_id", nullable = false)
    private Site site;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assigned_to", nullable = false)
    private User assignedTo;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private ComplianceStatus status = ComplianceStatus.PENDING;

    private LocalDate assessmentDate;

    private LocalDate dueDate;

    @Column(length = 2000)
    private String remarks;

    @Column(length = 500)
    private String evidenceReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recurring_schedule_id")
    private RecurringSchedule recurringSchedule;

    private LocalDateTime reviewedAt;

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

    public ComplianceRequirement getRequirement() { return requirement; }
    public void setRequirement(ComplianceRequirement value) { this.requirement = value; }

    public Site getSite() { return site; }
    public void setSite(Site value) { this.site = value; }

    public User getAssignedTo() { return assignedTo; }
    public void setAssignedTo(User value) { this.assignedTo = value; }

    public ComplianceStatus getStatus() { return status; }
    public void setStatus(ComplianceStatus value) { this.status = value; }

    public LocalDate getAssessmentDate() { return assessmentDate; }
    public void setAssessmentDate(LocalDate value) { this.assessmentDate = value; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate value) { this.dueDate = value; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String value) { this.remarks = value; }

    public String getEvidenceReference() { return evidenceReference; }
    public void setEvidenceReference(String value) { this.evidenceReference = value; }

    public User getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(User value) { this.reviewedBy = value; }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime value) { this.reviewedAt = value; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public RecurringSchedule getRecurringSchedule() {
        return recurringSchedule;
    }

    public void setRecurringSchedule(RecurringSchedule recurringSchedule) {
        this.recurringSchedule = recurringSchedule;
    }
}