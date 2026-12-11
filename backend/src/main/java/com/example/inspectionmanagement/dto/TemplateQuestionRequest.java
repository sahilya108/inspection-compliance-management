package com.example.inspectionmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TemplateQuestionRequest(
        @NotNull Long templateId,
        @NotBlank String questionText,
        String category,
        @NotNull Integer displayOrder,
        boolean required
) {}