package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.*;
import com.example.inspectionmanagement.enums.*;
import com.example.inspectionmanagement.exception.*;
import com.example.inspectionmanagement.repository.*;
import com.example.inspectionmanagement.service.InspectionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class InspectionServiceImpl implements InspectionService {

    private final InspectionRepository inspectionRepository;
    private final InspectionTemplateRepository templateRepository;
    private final TemplateQuestionRepository questionRepository;
    private final InspectionResultRepository resultRepository;
    private final SiteRepository siteRepository;
    private final AssetRepository assetRepository;
    private final UserRepository userRepository;

    public InspectionServiceImpl(
            InspectionRepository inspectionRepository,
            InspectionTemplateRepository templateRepository,
            TemplateQuestionRepository questionRepository,
            InspectionResultRepository resultRepository,
            SiteRepository siteRepository,
            AssetRepository assetRepository,
            UserRepository userRepository) {
        this.inspectionRepository = inspectionRepository;
        this.templateRepository = templateRepository;
        this.questionRepository = questionRepository;
        this.resultRepository = resultRepository;
        this.siteRepository = siteRepository;
        this.assetRepository = assetRepository;
        this.userRepository = userRepository;
    }

    @Override
    public InspectionResponse create(InspectionRequest r) {
        if (inspectionRepository.existsByInspectionCode(r.inspectionCode())) {
            throw new DuplicateResourceException("Inspection code already exists");
        }

        InspectionTemplate template = templateRepository.findById(r.templateId())
                .orElseThrow(() -> new ResourceNotFoundException("Template not found"));

        Site site = siteRepository.findById(r.siteId())
                .orElseThrow(() -> new ResourceNotFoundException("Site not found"));

        User inspector = userRepository.findById(r.inspectorId())
                .orElseThrow(() -> new ResourceNotFoundException("Inspector not found"));

        if (!template.isActive() || !site.isActive()) {
            throw new IllegalArgumentException("Template and Site must be active");
        }

        Asset asset = null;
        if (r.assetId() != null) {
            asset = assetRepository.findById(r.assetId())
                    .orElseThrow(() -> new ResourceNotFoundException("Asset not found"));

            if (!asset.isActive() || !asset.getSite().getId().equals(site.getId())) {
                throw new IllegalArgumentException(
                        "Asset must be active and belong to the selected site");
            }
        }

        if (questionRepository.findByTemplateIdOrderByDisplayOrderAsc(template.getId())
                .isEmpty()) {
            throw new IllegalArgumentException("Template must have at least one question");
        }

        Inspection i = new Inspection();
        i.setInspectionCode(r.inspectionCode());
        i.setTemplate(template);
        i.setSite(site);
        i.setAsset(asset);
        i.setInspector(inspector);
        i.setScheduledDate(r.scheduledDate());
        i.setPriority(r.priority() == null ? InspectionPriority.MEDIUM : r.priority());
        i.setRemarks(r.remarks());

        return InspectionResponse.from(inspectionRepository.save(i));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InspectionResponse> getAll() {
        return inspectionRepository.findAll().stream()
                .map(InspectionResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InspectionResponse getById(Long id) {
        return InspectionResponse.from(findInspection(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InspectionResponse> getBySite(Long siteId) {
        if (!siteRepository.existsById(siteId)) {
            throw new ResourceNotFoundException("Site not found: " + siteId);
        }
        return inspectionRepository.findBySiteId(siteId).stream()
                .map(InspectionResponse::from).toList();
    }

    @Override
    public InspectionResponse start(Long id) {
        Inspection i = findInspection(id);

        if (i.getStatus() != InspectionStatus.SCHEDULED) {
            throw new IllegalArgumentException("Only scheduled inspections can be started");
        }

        i.setStatus(InspectionStatus.IN_PROGRESS);
        return InspectionResponse.from(inspectionRepository.save(i));
    }

    @Override
    public InspectionResultResponse submitResult(
            Long id, InspectionResultRequest r) {

        Inspection i = findInspection(id);

        if (i.getStatus() != InspectionStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("Inspection must be in progress");
        }

        TemplateQuestion q = questionRepository.findById(r.questionId())
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));

        if (!q.getTemplate().getId().equals(i.getTemplate().getId())) {
            throw new IllegalArgumentException(
                    "Question does not belong to this inspection template");
        }

        if (resultRepository.existsByInspectionIdAndQuestionId(id, q.getId())) {
            throw new DuplicateResourceException(
                    "Result already submitted for this question");
        }

        // Validate answer according to question response type
        switch (q.getResponseType()) {

            case YES_NO -> {
                if (r.responseValue() == null ||
                        !(r.responseValue().equalsIgnoreCase("YES") ||
                                r.responseValue().equalsIgnoreCase("NO"))) {
                    throw new IllegalArgumentException(
                            "Answer must be YES or NO");
                }
            }

            case PASS_FAIL -> {
                if (r.resultStatus() == null) {
                    throw new IllegalArgumentException(
                            "Result status is required for PASS_FAIL questions");
                }
            }

            case TEXT -> {
                if (r.responseValue() == null ||
                        r.responseValue().isBlank()) {
                    throw new IllegalArgumentException(
                            "Text answer is required");
                }
            }

            case NUMBER -> {
                try {
                    Double.parseDouble(r.responseValue());
                } catch (Exception e) {
                    throw new IllegalArgumentException(
                            "Answer must be a valid number");
                }
            }
        }

        InspectionResult result = new InspectionResult();

        result.setInspection(i);
        result.setQuestion(q);
        result.setResultStatus(r.resultStatus());
        result.setResponseValue(r.responseValue());
        result.setRemarks(r.remarks());
        result.setEvidenceReference(r.evidenceReference());

        return InspectionResultResponse.from(resultRepository.save(result));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InspectionResultResponse> getResults(Long id) {
        findInspection(id);
        return resultRepository.findByInspectionId(id).stream()
                .map(InspectionResultResponse::from).toList();
    }

    @Override
    public InspectionResponse complete(Long id) {
        Inspection i = findInspection(id);

        if (i.getStatus() != InspectionStatus.IN_PROGRESS) {
            throw new IllegalArgumentException("Only in-progress inspections can be completed");
        }

        List<TemplateQuestion> questions =
                questionRepository.findByTemplateIdOrderByDisplayOrderAsc(
                        i.getTemplate().getId());

        List<InspectionResult> results = resultRepository.findByInspectionId(id);

        long submittedRequired = results.stream()
                .filter(r -> r.getQuestion().isRequired()).count();

        long requiredQuestions = questions.stream()
                .filter(TemplateQuestion::isRequired).count();

        if (submittedRequired < requiredQuestions) {
            throw new IllegalArgumentException(
                    "Submit results for all required questions before completing inspection");
        }

        i.setStatus(InspectionStatus.COMPLETED);
        i.setCompletedDate(LocalDate.now());

        return InspectionResponse.from(inspectionRepository.save(i));
    }

    private Inspection findInspection(Long id) {
        return inspectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inspection not found: " + id));
    }
}