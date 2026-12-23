package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.*;
import com.example.inspectionmanagement.enums.*;
import com.example.inspectionmanagement.exception.*;
import com.example.inspectionmanagement.repository.*;
import com.example.inspectionmanagement.service.InspectionService;

import com.example.inspectionmanagement.service.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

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
    private final NotificationService notificationService;

    public InspectionServiceImpl(
            InspectionRepository inspectionRepository,
            InspectionTemplateRepository templateRepository,
            TemplateQuestionRepository questionRepository,
            InspectionResultRepository resultRepository,
            SiteRepository siteRepository,
            AssetRepository assetRepository,
            UserRepository userRepository, NotificationService notificationService) {

        this.inspectionRepository = inspectionRepository;
        this.templateRepository = templateRepository;
        this.questionRepository = questionRepository;
        this.resultRepository = resultRepository;
        this.siteRepository = siteRepository;
        this.assetRepository = assetRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    // =========================
    // CURRENT USER
    // =========================

    private User getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {

            throw new IllegalArgumentException("User is not authenticated");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Current user not found"));
    }

    private void validateManagerRole(User user) {

        if (user.getRole() != Role.SYSTEM_ADMIN
                && user.getRole() != Role.ORG_ADMIN
                && user.getRole() != Role.MANAGER) {

            throw new IllegalArgumentException(
                    "Only managers and administrators can manage assignments");
        }
    }

    private void validateInspector(User inspector) {

        if (!inspector.isActive()) {
            throw new IllegalArgumentException("Inspector is inactive");
        }

        if (inspector.getRole() != Role.INSPECTOR) {
            throw new IllegalArgumentException(
                    "Selected user must have INSPECTOR role");
        }
    }

    private void validateAssignedInspector(Inspection inspection, User currentUser) {

        if (currentUser.getRole() != Role.INSPECTOR
                || !Objects.equals(
                currentUser.getId(),
                inspection.getInspector().getId())) {

            throw new IllegalArgumentException(
                    "Only the assigned inspector can perform this action");
        }
    }

    // =========================
    // CREATE INSPECTION
    // =========================

    @Override
    public InspectionResponse create(InspectionRequest r) {

        User manager = getCurrentUser();
        validateManagerRole(manager);

        if (inspectionRepository.existsByInspectionCode(r.inspectionCode())) {
            throw new DuplicateResourceException(
                    "Inspection code already exists");
        }

        InspectionTemplate template = templateRepository.findById(r.templateId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Template not found"));

        Site site = siteRepository.findById(r.siteId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Site not found"));

        User inspector = userRepository.findById(r.inspectorId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Inspector not found"));

        if (!template.isActive() || !site.isActive()) {
            throw new IllegalArgumentException(
                    "Template and Site must be active");
        }

        validateInspector(inspector);

        Asset asset = null;

        if (r.assetId() != null) {

            asset = assetRepository.findById(r.assetId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Asset not found"));

            if (!asset.isActive()
                    || !asset.getSite().getId().equals(site.getId())) {

                throw new IllegalArgumentException(
                        "Asset must be active and belong to the selected site");
            }
        }

        if (questionRepository
                .findByTemplateIdOrderByDisplayOrderAsc(template.getId())
                .isEmpty()) {

            throw new IllegalArgumentException(
                    "Template must have at least one question");
        }

        if (r.dueDate() != null
                && r.dueDate().isBefore(r.scheduledDate())) {

            throw new IllegalArgumentException(
                    "Due date cannot be before scheduled date");
        }

        Inspection inspection = new Inspection();

        inspection.setInspectionCode(r.inspectionCode());
        inspection.setTemplate(template);
        inspection.setSite(site);
        inspection.setAsset(asset);
        inspection.setInspector(inspector);
        inspection.setScheduledDate(r.scheduledDate());
        inspection.setDueDate(r.dueDate());
        inspection.setAssignedBy(manager);
        inspection.setAssignmentStatus(AssignmentStatus.ASSIGNED);
        inspection.setPriority(
                r.priority() == null
                        ? InspectionPriority.MEDIUM
                        : r.priority());
        inspection.setRemarks(r.remarks());

        Inspection saved = inspectionRepository.save(inspection);

        notificationService.createNotification(
                inspector.getId(),
                NotificationType.INSPECTION_ASSIGNED,
                NotificationPriority.HIGH,
                "New Inspection Assigned",
                "You have been assigned inspection " + saved.getInspectionCode(),
                "INSPECTION",
                saved.getId(),
                "INSPECTION_ASSIGNED_" + saved.getId()
        );

        return InspectionResponse.from(saved);
    }

    // =========================
    // GET ALL INSPECTIONS
    // =========================

    @Override
    @Transactional(readOnly = true)
    public List<InspectionResponse> getAll() {

        return inspectionRepository.findAll()
                .stream()
                .map(InspectionResponse::from)
                .toList();
    }

    // =========================
    // GET INSPECTION BY ID
    // =========================

    @Override
    @Transactional(readOnly = true)
    public InspectionResponse getById(Long id) {

        return InspectionResponse.from(findInspection(id));
    }

    // =========================
    // GET INSPECTIONS BY SITE
    // =========================

    @Override
    @Transactional(readOnly = true)
    public List<InspectionResponse> getBySite(Long siteId) {

        if (!siteRepository.existsById(siteId)) {
            throw new ResourceNotFoundException(
                    "Site not found: " + siteId);
        }

        return inspectionRepository.findBySiteId(siteId)
                .stream()
                .map(InspectionResponse::from)
                .toList();
    }

    // =========================
    // START INSPECTION
    // =========================

    @Override
    public InspectionResponse start(Long id) {

        Inspection inspection = findInspection(id);

        if (inspection.getStatus() != InspectionStatus.SCHEDULED) {
            throw new IllegalArgumentException(
                    "Only scheduled inspections can be started");
        }

        User currentUser = getCurrentUser();

        validateAssignedInspector(inspection, currentUser);

        if (inspection.getAssignmentStatus() != AssignmentStatus.ACCEPTED) {
            throw new IllegalArgumentException(
                    "Accept the assignment before starting the inspection");
        }

        inspection.setStatus(InspectionStatus.IN_PROGRESS);

        return InspectionResponse.from(
                inspectionRepository.save(inspection));
    }

    // =========================
    // SUBMIT INSPECTION RESULT
    // =========================

    @Override
    public InspectionResultResponse submitResult(
            Long id,
            InspectionResultRequest r) {

        Inspection inspection = findInspection(id);

        if (inspection.getStatus() != InspectionStatus.IN_PROGRESS) {
            throw new IllegalArgumentException(
                    "Inspection must be in progress");
        }

        User currentUser = getCurrentUser();
        validateAssignedInspector(inspection, currentUser);

        TemplateQuestion question = questionRepository.findById(r.questionId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Question not found"));

        if (!question.getTemplate().getId()
                .equals(inspection.getTemplate().getId())) {

            throw new IllegalArgumentException(
                    "Question does not belong to this inspection template");
        }

        if (resultRepository.existsByInspectionIdAndQuestionId(
                id, question.getId())) {

            throw new DuplicateResourceException(
                    "Result already submitted for this question");
        }

        // Validate answer according to question response type
        switch (question.getResponseType()) {

            case YES_NO -> {

                if (r.responseValue() == null
                        || !(r.responseValue().equalsIgnoreCase("YES")
                        || r.responseValue().equalsIgnoreCase("NO"))) {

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

                if (r.responseValue() == null
                        || r.responseValue().isBlank()) {

                    throw new IllegalArgumentException(
                            "Text answer is required");
                }
            }

            case NUMBER -> {

                try {

                    if (r.responseValue() == null
                            || r.responseValue().isBlank()) {
                        throw new NumberFormatException();
                    }

                    Double.parseDouble(r.responseValue());

                } catch (NumberFormatException e) {

                    throw new IllegalArgumentException(
                            "Answer must be a valid number");
                }
            }
        }

        InspectionResult result = new InspectionResult();

        result.setInspection(inspection);
        result.setQuestion(question);
        result.setResultStatus(r.resultStatus());
        result.setResponseValue(r.responseValue());
        result.setRemarks(r.remarks());
        result.setEvidenceReference(r.evidenceReference());

        return InspectionResultResponse.from(
                resultRepository.save(result));
    }

    // =========================
    // GET INSPECTION RESULTS
    // =========================

    @Override
    @Transactional(readOnly = true)
    public List<InspectionResultResponse> getResults(Long id) {

        findInspection(id);

        return resultRepository.findByInspectionId(id)
                .stream()
                .map(InspectionResultResponse::from)
                .toList();
    }

    // =========================
    // COMPLETE INSPECTION
    // =========================

    @Override
    public InspectionResponse complete(Long id) {

        Inspection inspection = findInspection(id);

        if (inspection.getStatus() != InspectionStatus.IN_PROGRESS) {
            throw new IllegalArgumentException(
                    "Only in-progress inspections can be completed");
        }

        User currentUser = getCurrentUser();
        validateAssignedInspector(inspection, currentUser);

        List<TemplateQuestion> questions =
                questionRepository.findByTemplateIdOrderByDisplayOrderAsc(
                        inspection.getTemplate().getId());

        List<InspectionResult> results =
                resultRepository.findByInspectionId(id);

        long submittedRequired = results.stream()
                .filter(result -> result.getQuestion().isRequired())
                .count();

        long requiredQuestions = questions.stream()
                .filter(TemplateQuestion::isRequired)
                .count();

        if (submittedRequired < requiredQuestions) {
            throw new IllegalArgumentException(
                    "Submit results for all required questions before completing inspection");
        }

        inspection.setStatus(InspectionStatus.COMPLETED);
        inspection.setCompletedDate(LocalDate.now());

        return InspectionResponse.from(
                inspectionRepository.save(inspection));
    }

    // =========================
    // FIND INSPECTION
    // =========================

    private Inspection findInspection(Long id) {

        return inspectionRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Inspection not found: " + id));
    }

    // =========================
    // REASSIGN INSPECTION
    // =========================

    @Override
    public InspectionResponse reassign(
            Long id,
            AssignmentRequest request) {

        User manager = getCurrentUser();
        validateManagerRole(manager);

        Inspection inspection = findInspection(id);

        if (inspection.getStatus() == InspectionStatus.IN_PROGRESS
                || inspection.getStatus() == InspectionStatus.COMPLETED
                || inspection.getStatus() == InspectionStatus.CANCELLED) {

            throw new IllegalArgumentException(
                    "Cannot reassign an inspection that has already started or finished");
        }

        if (request.dueDate() == null
                || request.dueDate().isBefore(inspection.getScheduledDate())) {

            throw new IllegalArgumentException(
                    "Due date cannot be before scheduled date");
        }

        User inspector = userRepository.findById(request.inspectorId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Inspector not found"));

        validateInspector(inspector);

        inspection.setInspector(inspector);
        inspection.setDueDate(request.dueDate());
        inspection.setAssignedBy(manager);
        inspection.setAssignmentStatus(AssignmentStatus.ASSIGNED);

        Inspection saved = inspectionRepository.save(inspection);

        notificationService.createNotification(
                inspector.getId(),
                NotificationType.INSPECTION_ASSIGNED,
                NotificationPriority.HIGH,
                "Inspection Reassigned",
                "Inspection " + saved.getInspectionCode() + " has been assigned to you.",
                "INSPECTION",
                saved.getId(),
                "INSPECTION_REASSIGNED_" + saved.getId() + "_"
                        + inspector.getId() + "_" + saved.getDueDate()
        );

        return InspectionResponse.from(saved);
    }

    // =========================
    // ACCEPT ASSIGNMENT
    // =========================

    @Override
    public InspectionResponse acceptAssignment(Long id) {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.INSPECTOR) {
            throw new IllegalArgumentException(
                    "Only inspectors can accept assignments");
        }

        Inspection inspection = findInspection(id);

        if (!Objects.equals(
                inspection.getInspector().getId(),
                currentUser.getId())) {

            throw new IllegalArgumentException(
                    "You cannot accept another inspector's assignment");
        }

        if (inspection.getAssignmentStatus() != AssignmentStatus.ASSIGNED) {
            throw new IllegalArgumentException(
                    "Only assigned inspections can be accepted");
        }

        inspection.setAssignmentStatus(AssignmentStatus.ACCEPTED);

        Inspection saved = inspectionRepository.save(inspection);

        if (saved.getAssignedBy() != null) {
            notificationService.createNotification(
                    saved.getAssignedBy().getId(),
                    NotificationType.ASSIGNMENT_ACCEPTED,
                    NotificationPriority.MEDIUM,
                    "Inspection Assignment Accepted",
                    currentUser.getFullName() + " accepted inspection "
                            + saved.getInspectionCode(),
                    "INSPECTION",
                    saved.getId(),
                    "ASSIGNMENT_ACCEPTED_" + saved.getId()
            );
        }

        return InspectionResponse.from(saved);
    }

    // =========================
    // REJECT ASSIGNMENT
    // =========================

    @Override
    public InspectionResponse rejectAssignment(
            Long id,
            AssignmentDecisionRequest request) {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.INSPECTOR) {
            throw new IllegalArgumentException(
                    "Only inspectors can reject assignments");
        }

        Inspection inspection = findInspection(id);

        if (!Objects.equals(
                inspection.getInspector().getId(),
                currentUser.getId())) {

            throw new IllegalArgumentException(
                    "You cannot reject another inspector's assignment");
        }

        if (inspection.getAssignmentStatus() != AssignmentStatus.ASSIGNED) {
            throw new IllegalArgumentException(
                    "Only assigned inspections can be rejected");
        }

        if (request.remarks() == null
                || request.remarks().isBlank()) {

            throw new IllegalArgumentException(
                    "Rejection remarks are required");
        }

        inspection.setAssignmentStatus(AssignmentStatus.REJECTED);

        // Preserve the original inspection remarks.
        // Rejection reason is not stored separately by this implementation.

        Inspection saved = inspectionRepository.save(inspection);

        if (saved.getAssignedBy() != null) {
            notificationService.createNotification(
                    saved.getAssignedBy().getId(),
                    NotificationType.ASSIGNMENT_REJECTED,
                    NotificationPriority.HIGH,
                    "Inspection Assignment Rejected",
                    currentUser.getFullName() + " rejected inspection "
                            + saved.getInspectionCode()
                            + ". Remarks: " + request.remarks(),
                    "INSPECTION",
                    saved.getId(),
                    "ASSIGNMENT_REJECTED_" + saved.getId()
            );
        }

        return InspectionResponse.from(saved);
    }

    // =========================
    // GET MY ASSIGNMENTS
    // =========================

    @Override
    @Transactional(readOnly = true)
    public List<InspectionResponse> getMyAssignments() {

        User currentUser = getCurrentUser();

        if (currentUser.getRole() != Role.INSPECTOR) {
            throw new IllegalArgumentException(
                    "Only inspectors can view their assignments");
        }

        return inspectionRepository
                .findByInspectorIdOrderByScheduledDateAsc(currentUser.getId())
                .stream()
                .map(InspectionResponse::from)
                .toList();
    }

    // =========================
    // GET OVERDUE INSPECTIONS
    // =========================

    @Override
    @Transactional(readOnly = true)
    public List<InspectionResponse> getOverdueInspections() {

        User currentUser = getCurrentUser();
        validateManagerRole(currentUser);

        return inspectionRepository.findByDueDateBeforeAndStatusNotIn(
                        LocalDate.now(),
                        List.of(
                                InspectionStatus.COMPLETED,
                                InspectionStatus.CANCELLED
                        ))
                .stream()
                .map(InspectionResponse::from)
                .toList();
    }
}
