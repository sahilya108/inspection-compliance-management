package com.example.inspectionmanagement.entity;

import com.example.inspectionmanagement.enums.InspectionPriority;
import com.example.inspectionmanagement.enums.InspectionStatus;
import com.example.inspectionmanagement.enums.AssignmentStatus;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "inspections",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_inspection_schedule_occurrence",
                        columnNames = {"recurring_schedule_id", "scheduled_date"}
                )
        }
)
public class Inspection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String inspectionCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "template_id", nullable = false)
    private InspectionTemplate template;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "site_id", nullable = false)
    private Site site;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id")
    private Asset asset;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inspector_id", nullable = false)
    private User inspector;

    private LocalDate scheduledDate;
    private LocalDate completedDate;

    @Enumerated(EnumType.STRING)
    private InspectionStatus status = InspectionStatus.SCHEDULED;

    @Enumerated(EnumType.STRING)
    private InspectionPriority priority = InspectionPriority.MEDIUM;

    @Column(length = 1000)
    private String remarks;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by_id")
    private User assignedBy;

    @Enumerated(EnumType.STRING)
    @Column(name = "assignment_status", length = 20)
    private AssignmentStatus assignmentStatus = AssignmentStatus.ASSIGNED;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recurring_schedule_id")
    private RecurringSchedule recurringSchedule;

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
    public String getInspectionCode() { return inspectionCode; }
    public void setInspectionCode(String value) { this.inspectionCode = value; }
    public InspectionTemplate getTemplate() { return template; }
    public void setTemplate(InspectionTemplate value) { this.template = value; }
    public Site getSite() { return site; }
    public void setSite(Site value) { this.site = value; }
    public Asset getAsset() { return asset; }
    public void setAsset(Asset value) { this.asset = value; }
    public User getInspector() { return inspector; }
    public void setInspector(User value) { this.inspector = value; }
    public LocalDate getScheduledDate() { return scheduledDate; }
    public void setScheduledDate(LocalDate value) { this.scheduledDate = value; }
    public LocalDate getCompletedDate() { return completedDate; }
    public void setCompletedDate(LocalDate value) { this.completedDate = value; }
    public InspectionStatus getStatus() { return status; }
    public void setStatus(InspectionStatus value) { this.status = value; }
    public InspectionPriority getPriority() { return priority; }
    public void setPriority(InspectionPriority value) { this.priority = value; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String value) { this.remarks = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public User getAssignedBy() {
        return assignedBy;
    }

    public void setAssignedBy(User assignedBy) {
        this.assignedBy = assignedBy;
    }

    public AssignmentStatus getAssignmentStatus() {
        return assignmentStatus;
    }

    public void setAssignmentStatus(AssignmentStatus assignmentStatus) {
        this.assignmentStatus = assignmentStatus;
    }

    public RecurringSchedule getRecurringSchedule() {
        return recurringSchedule;
    }

    public void setRecurringSchedule(RecurringSchedule recurringSchedule) {
        this.recurringSchedule = recurringSchedule;
    }
}