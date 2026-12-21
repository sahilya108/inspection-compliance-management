package com.example.inspectionmanagement.entity;

import com.example.inspectionmanagement.enums.InspectionResultStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "inspection_results",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"inspection_id", "question_id"}
        )
)
public class InspectionResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inspection_id", nullable = false)
    private Inspection inspection;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private TemplateQuestion question;

    @Enumerated(EnumType.STRING)
    private InspectionResultStatus resultStatus;

    @Column(length = 2000)
    private String responseValue;

    @Column(length = 1000)
    private String remarks;

    private String evidenceReference;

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
    public Inspection getInspection() { return inspection; }
    public void setInspection(Inspection value) { this.inspection = value; }
    public TemplateQuestion getQuestion() { return question; }
    public void setQuestion(TemplateQuestion value) { this.question = value; }
    public InspectionResultStatus getResultStatus() { return resultStatus; }
    public void setResultStatus(InspectionResultStatus value) { this.resultStatus = value; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String value) { this.remarks = value; }
    public String getEvidenceReference() { return evidenceReference; }
    public void setEvidenceReference(String value) { this.evidenceReference = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getResponseValue() {
        return responseValue;
    }

    public void setResponseValue(String responseValue) {
        this.responseValue = responseValue;
    }
}