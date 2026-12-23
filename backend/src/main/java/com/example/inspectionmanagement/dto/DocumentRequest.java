package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.enums.DocumentCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DocumentRequest {

    @NotBlank
    private String title;

    private String description;

    @NotNull
    private DocumentCategory category;

    private Long inspectionId;
    private Long siteId;
    private Long assetId;
    private Long correctiveActionId;

    private String externalReference;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        this.description = description;
    }

    public DocumentCategory getCategory() { return category; }
    public void setCategory(DocumentCategory category) {
        this.category = category;
    }

    public Long getInspectionId() { return inspectionId; }
    public void setInspectionId(Long inspectionId) {
        this.inspectionId = inspectionId;
    }

    public Long getSiteId() { return siteId; }
    public void setSiteId(Long siteId) { this.siteId = siteId; }

    public Long getAssetId() { return assetId; }
    public void setAssetId(Long assetId) { this.assetId = assetId; }

    public Long getCorrectiveActionId() { return correctiveActionId; }
    public void setCorrectiveActionId(Long correctiveActionId) {
        this.correctiveActionId = correctiveActionId;
    }

    public String getExternalReference() { return externalReference; }
    public void setExternalReference(String externalReference) {
        this.externalReference = externalReference;
    }
}