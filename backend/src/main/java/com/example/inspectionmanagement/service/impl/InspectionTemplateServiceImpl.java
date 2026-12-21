package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.*;
import com.example.inspectionmanagement.exception.*;
import com.example.inspectionmanagement.repository.*;
import com.example.inspectionmanagement.service.InspectionTemplateService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InspectionTemplateServiceImpl implements InspectionTemplateService {

    private final InspectionTemplateRepository templateRepository;
    private final TemplateQuestionRepository questionRepository;

    public InspectionTemplateServiceImpl(
            InspectionTemplateRepository templateRepository,
            TemplateQuestionRepository questionRepository) {
        this.templateRepository = templateRepository;
        this.questionRepository = questionRepository;
    }

    @Override
    public InspectionTemplateResponse create(InspectionTemplateRequest r) {
        if (templateRepository.existsByTemplateCode(r.templateCode())) {
            throw new DuplicateResourceException("Template code already exists");
        }

        InspectionTemplate t = new InspectionTemplate();
        map(r, t);
        return InspectionTemplateResponse.from(templateRepository.save(t));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InspectionTemplateResponse> getAll() {
        return templateRepository.findAll().stream()
                .map(InspectionTemplateResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InspectionTemplateResponse getById(Long id) {
        return InspectionTemplateResponse.from(findTemplate(id));
    }

    @Override
    public InspectionTemplateResponse update(Long id, InspectionTemplateRequest r) {
        InspectionTemplate t = findTemplate(id);

        if (templateRepository.existsByTemplateCodeAndIdNot(r.templateCode(), id)) {
            throw new DuplicateResourceException("Template code already exists");
        }

        map(r, t);
        return InspectionTemplateResponse.from(templateRepository.save(t));
    }

    @Override
    public void deactivate(Long id) {
        InspectionTemplate t = findTemplate(id);
        t.setActive(false);
        templateRepository.save(t);
    }

    @Override
    public TemplateQuestionResponse addQuestion(TemplateQuestionRequest r) {
        InspectionTemplate t = findTemplate(r.templateId());

        if (!t.isActive()) {
            throw new IllegalArgumentException(
                    "Cannot add question to inactive template"
            );
        }

        TemplateQuestion q = new TemplateQuestion();

        q.setTemplate(t);
        q.setQuestionText(r.questionText());
        q.setCategory(r.category());
        q.setDisplayOrder(r.displayOrder());
        q.setRequired(r.required());

        q.setRiskLevel(
                r.riskLevel() != null
                        ? r.riskLevel()
                        : QuestionRiskLevel.MEDIUM
        );

        q.setEvidenceRequired(r.evidenceRequired());
        q.setRegulatoryReference(r.regulatoryReference());
        q.setResponseType(
                r.responseType() != null
                        ? r.responseType()
                        : QuestionResponseType.PASS_FAIL
        );

        return TemplateQuestionResponse.from(questionRepository.save(q));
    }

    @Override
    @Transactional(readOnly = true)
    public List<TemplateQuestionResponse> getQuestions(Long templateId) {
        findTemplate(templateId);
        return questionRepository.findByTemplateIdOrderByDisplayOrderAsc(templateId)
                .stream().map(TemplateQuestionResponse::from).toList();
    }

    private InspectionTemplate findTemplate(Long id) {
        return templateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inspection template not found: " + id));
    }

    private void map(InspectionTemplateRequest r, InspectionTemplate t) {
        t.setTemplateName(r.templateName());
        t.setTemplateCode(r.templateCode());
        t.setDescription(r.description());
        t.setCategory(r.category());
        t.setInspectionType(r.inspectionType());
    }
}