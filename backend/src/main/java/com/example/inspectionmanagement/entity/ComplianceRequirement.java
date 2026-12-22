package com.example.inspectionmanagement.entity;

import com.example.inspectionmanagement.enums.ComplianceFrequency;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "compliance_requirements",
        uniqueConstraints = @UniqueConstraint(
                columnNames = "requirement_code"
        )
)
public class ComplianceRequirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String requirementCode;

    @Column(nullable = false, length = 200)
    private String requirementTitle;

    @Column(length = 2000)
    private String description;

    @Column(length = 100)
    private String category;

    @Column(length = 500)
    private String regulatoryReference;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private QuestionRiskLevel riskLevel = QuestionRiskLevel.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private ComplianceFrequency frequency;

    private boolean active = true;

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

    public String getRequirementCode() { return requirementCode; }
    public void setRequirementCode(String value) { this.requirementCode = value; }

    public String getRequirementTitle() { return requirementTitle; }
    public void setRequirementTitle(String value) { this.requirementTitle = value; }

    public String getDescription() { return description; }
    public void setDescription(String value) { this.description = value; }

    public String getCategory() { return category; }
    public void setCategory(String value) { this.category = value; }

    public String getRegulatoryReference() { return regulatoryReference; }
    public void setRegulatoryReference(String value) { this.regulatoryReference = value; }

    public QuestionRiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(QuestionRiskLevel value) { this.riskLevel = value; }

    public ComplianceFrequency getFrequency() { return frequency; }
    public void setFrequency(ComplianceFrequency value) { this.frequency = value; }

    public boolean isActive() { return active; }
    public void setActive(boolean value) { this.active = value; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}