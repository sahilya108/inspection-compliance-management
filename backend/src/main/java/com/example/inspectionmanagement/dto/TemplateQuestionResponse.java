package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.TemplateQuestion;
import com.example.inspectionmanagement.entity.QuestionRiskLevel;
import com.example.inspectionmanagement.entity.QuestionResponseType;

public record TemplateQuestionResponse(
        Long id,
        Long templateId,
        String questionText,
        String category,
        Integer displayOrder,
        boolean required,
        QuestionRiskLevel riskLevel,
        boolean evidenceRequired,
        String regulatoryReference,
        QuestionResponseType responseType
) {
    public static TemplateQuestionResponse from(TemplateQuestion q) {
        return new TemplateQuestionResponse(
                q.getId(),
                q.getTemplate().getId(),
                q.getQuestionText(),
                q.getCategory(),
                q.getDisplayOrder(),
                q.isRequired(),
                q.getRiskLevel(),
                q.isEvidenceRequired(),
                q.getRegulatoryReference(),
                q.getResponseType()
        );
    }
}