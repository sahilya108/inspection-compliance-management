package com.example.inspectionmanagement.dto;

import com.example.inspectionmanagement.entity.TemplateQuestion;

public record TemplateQuestionResponse(
        Long id,
        Long templateId,
        String questionText,
        String category,
        Integer displayOrder,
        boolean required
) {
    public static TemplateQuestionResponse from(TemplateQuestion q) {
        return new TemplateQuestionResponse(
                q.getId(), q.getTemplate().getId(), q.getQuestionText(),
                q.getCategory(), q.getDisplayOrder(), q.isRequired()
        );
    }
}