package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;
import java.util.List;

public interface InspectionTemplateService {
    InspectionTemplateResponse create(InspectionTemplateRequest request);
    List<InspectionTemplateResponse> getAll();
    InspectionTemplateResponse getById(Long id);
    InspectionTemplateResponse update(Long id, InspectionTemplateRequest request);
    void deactivate(Long id);
    TemplateQuestionResponse addQuestion(TemplateQuestionRequest request);
    List<TemplateQuestionResponse> getQuestions(Long templateId);
}