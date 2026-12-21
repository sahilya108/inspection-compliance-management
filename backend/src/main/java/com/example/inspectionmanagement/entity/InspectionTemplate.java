package com.example.inspectionmanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "inspection_templates")
public class InspectionTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String templateName;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false, unique = true, length = 50)
    private String templateCode;
    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private InspectionType inspectionType;

    private String category;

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
    public String getTemplateName() { return templateName; }
    public void setTemplateName(String value) { this.templateName = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { this.description = value; }
    public String getTemplateCode() { return templateCode; }
    public void setTemplateCode(String value) { this.templateCode = value; }
    public String getCategory() { return category; }
    public void setCategory(String value) { this.category = value; }
    public boolean isActive() { return active; }
    public void setActive(boolean value) { this.active = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public InspectionType getInspectionType() {
        return inspectionType;
    }

    public void setInspectionType(InspectionType inspectionType) {
        this.inspectionType = inspectionType;
    }
}