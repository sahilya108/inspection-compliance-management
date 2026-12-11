package com.example.inspectionmanagement.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "template_questions")
public class TemplateQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "template_id", nullable = false)
    private InspectionTemplate template;

    @Column(nullable = false, length = 500)
    private String questionText;

    private String category;

    private Integer displayOrder;

    private boolean required = true;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public InspectionTemplate getTemplate() { return template; }
    public void setTemplate(InspectionTemplate value) { this.template = value; }
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String value) { this.questionText = value; }
    public String getCategory() { return category; }
    public void setCategory(String value) { this.category = value; }
    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer value) { this.displayOrder = value; }
    public boolean isRequired() { return required; }
    public void setRequired(boolean value) { this.required = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}