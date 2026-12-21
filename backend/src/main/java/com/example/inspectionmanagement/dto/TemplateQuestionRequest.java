package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.QuestionRiskLevel;
import com.example.inspectionmanagement.entity.QuestionResponseType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TemplateQuestionRequest(
        @NotNull Long templateId,
        @NotBlank String questionText,
        String category,
        @NotNull Integer displayOrder,
        boolean required,
        QuestionRiskLevel riskLevel,
        boolean evidenceRequired,
        @Size(max = 500) String regulatoryReference,
        QuestionResponseType responseType
) {}