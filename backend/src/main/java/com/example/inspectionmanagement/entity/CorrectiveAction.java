package com.example.inspectionmanagement.entity;

import com.example.inspectionmanagement.enums.CorrectiveActionStatus;
import com.example.inspectionmanagement.enums.InspectionPriority;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "corrective_actions")
public class CorrectiveAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inspection_result_id", nullable = false)
    private InspectionResult inspectionResult;

    @Column(nullable = false, length = 500)
    private String actionTitle;

    @Column(length = 1500)
    private String description;

    private String assignedTo;

    private LocalDate dueDate;
    private LocalDate completedDate;

    @Enumerated(EnumType.STRING)

    private InspectionPriority priority = InspectionPriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    private CorrectiveActionStatus status = CorrectiveActionStatus.OPEN;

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
    public InspectionResult getInspectionResult() { return inspectionResult; }
    public void setInspectionResult(InspectionResult value) { this.inspectionResult = value; }
    public String getActionTitle() { return actionTitle; }
    public void setActionTitle(String value) { this.actionTitle = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { this.description = value; }
    public String getAssignedTo() { return assignedTo; }
    public void setAssignedTo(String value) { this.assignedTo = value; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate value) { this.dueDate = value; }
    public LocalDate getCompletedDate() { return completedDate; }
    public void setCompletedDate(LocalDate value) { this.completedDate = value; }
    public InspectionPriority getPriority() { return priority; }
    public void setPriority(InspectionPriority value) { this.priority = value; }
    public CorrectiveActionStatus getStatus() { return status; }
    public void setStatus(CorrectiveActionStatus value) { this.status = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}