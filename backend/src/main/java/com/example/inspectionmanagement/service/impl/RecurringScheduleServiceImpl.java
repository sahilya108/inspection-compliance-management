package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.*;
import com.example.inspectionmanagement.enums.*;
import com.example.inspectionmanagement.exception.ResourceNotFoundException;
import com.example.inspectionmanagement.repository.*;
import com.example.inspectionmanagement.service.RecurringScheduleService;
import com.example.inspectionmanagement.service.NotificationService;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class RecurringScheduleServiceImpl
        implements RecurringScheduleService {

    private final RecurringScheduleRepository scheduleRepository;
    private final InspectionRepository inspectionRepository;
    private final ComplianceAssessmentRepository assessmentRepository;
    private final InspectionTemplateRepository templateRepository;
    private final ComplianceRequirementRepository requirementRepository;
    private final SiteRepository siteRepository;
    private final AssetRepository assetRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public RecurringScheduleServiceImpl(
            RecurringScheduleRepository scheduleRepository,
            InspectionRepository inspectionRepository,
            ComplianceAssessmentRepository assessmentRepository,
            InspectionTemplateRepository templateRepository,
            ComplianceRequirementRepository requirementRepository,
            SiteRepository siteRepository,
            AssetRepository assetRepository,
            UserRepository userRepository,
            NotificationService notificationService) {

        this.scheduleRepository = scheduleRepository;
        this.inspectionRepository = inspectionRepository;
        this.assessmentRepository = assessmentRepository;
        this.templateRepository = templateRepository;
        this.requirementRepository = requirementRepository;
        this.siteRepository = siteRepository;
        this.assetRepository = assetRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    private User currentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    private RecurringSchedule findSchedule(Long id) {
        return scheduleRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Schedule not found"));
    }

    @Override
    public RecurringScheduleResponse create(
            RecurringScheduleRequest r) {

        User creator = currentUser();

        if (!creator.isActive()) {
            throw new IllegalArgumentException("Inactive user cannot create schedules");
        }

        if (r.endDate() != null
                && r.endDate().isBefore(r.startDate())) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date");
        }

        if (r.startDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Start date cannot be in the past");
        }

        if (!"INSPECTION".equals(r.scheduleType())
                && !"COMPLIANCE".equals(r.scheduleType())) {
            throw new IllegalArgumentException(
                    "Schedule type must be INSPECTION or COMPLIANCE");
        }

        Site site = siteRepository.findById(r.siteId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Site not found"));

        if (!site.isActive()) {
            throw new IllegalArgumentException("Site is inactive");
        }

        User assigned = userRepository.findById(r.assignedUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Assigned user not found"));

        if (!assigned.isActive()) {
            throw new IllegalArgumentException("Assigned user is inactive");
        }

        RecurringSchedule s = new RecurringSchedule();

        s.setScheduleName(r.scheduleName().trim());
        s.setScheduleType(r.scheduleType());
        s.setSite(site);
        s.setAssignedUser(assigned);
        s.setCreatedBy(creator);
        s.setFrequency(r.frequency());
        s.setStartDate(r.startDate());
        s.setNextRunDate(r.startDate());
        s.setEndDate(r.endDate());
        s.setDueDaysAfter(
                r.dueDaysAfter() == null ? 7 : r.dueDaysAfter());

        if ("INSPECTION".equals(r.scheduleType())) {

            if (r.templateId() == null || r.requirementId() != null) {
                throw new IllegalArgumentException(
                        "Inspection schedule requires templateId only");
            }

            InspectionTemplate template = templateRepository
                    .findById(r.templateId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Template not found"));

            if (!template.isActive()) {
                throw new IllegalArgumentException("Template is inactive");
            }

            s.setTemplate(template);

            if (r.assetId() != null) {
                Asset asset = assetRepository.findById(r.assetId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Asset not found"));

                if (!asset.isActive()
                        || !asset.getSite().getId().equals(site.getId())) {
                    throw new IllegalArgumentException(
                            "Asset must be active and belong to the selected site");
                }

                s.setAsset(asset);
            }

        } else {

            if (r.requirementId() == null
                    || r.templateId() != null
                    || r.assetId() != null) {
                throw new IllegalArgumentException(
                        "Compliance schedule requires requirementId only; templateId and assetId must be null");
            }

            ComplianceRequirement requirement = requirementRepository
                    .findById(r.requirementId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Requirement not found"));

            if (!requirement.isActive()) {
                throw new IllegalArgumentException(
                        "Compliance requirement is inactive");
            }

            s.setRequirement(requirement);
        }

        return RecurringScheduleResponse.from(
                scheduleRepository.save(s));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecurringScheduleResponse> getAll() {

        return scheduleRepository.findAll()
                .stream()
                .map(RecurringScheduleResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RecurringScheduleResponse getById(Long id) {
        return RecurringScheduleResponse.from(findSchedule(id));
    }

    @Override
    public RecurringScheduleResponse updateStatus(
            Long id,
            RecurringScheduleStatusRequest r) {

        RecurringSchedule s = findSchedule(id);

        if (s.getEndDate() != null
                && s.getEndDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "An expired schedule cannot be reactivated");
        }

        s.setActive(r.active());

        return RecurringScheduleResponse.from(
                scheduleRepository.save(s));
    }

    @Override
    public void delete(Long id) {
        RecurringSchedule s = findSchedule(id);

        // Soft delete: generated records remain untouched.
        s.setActive(false);
        scheduleRepository.save(s);
    }

    private LocalDate nextDate(
            LocalDate date,
            RecurrenceFrequency frequency) {

        return switch (frequency) {
            case DAILY -> date.plusDays(1);
            case WEEKLY -> date.plusWeeks(1);
            case MONTHLY -> date.plusMonths(1);
            case QUARTERLY -> date.plusMonths(3);
            case HALF_YEARLY -> date.plusMonths(6);
            case YEARLY -> date.plusYears(1);
        };
    }

    @Override
    public void generateDueSchedules() {

        LocalDate today = LocalDate.now();

        List<Long> dueIds = scheduleRepository.findDueSchedules(today)
                .stream()
                .map(RecurringSchedule::getId)
                .toList();

        for (Long id : dueIds) {
            generateOneSchedule(id, today);
        }
    }

    private void generateOneSchedule(Long id, LocalDate today) {

        RecurringSchedule s = scheduleRepository
                .findByIdForUpdate(id)
                .orElse(null);

        if (s == null || !s.isActive()) {
            return;
        }

        int generatedCount = 0;

        while (s.getNextRunDate() != null
                && !s.getNextRunDate().isAfter(today)
                && (s.getEndDate() == null
                || !s.getNextRunDate().isAfter(s.getEndDate()))) {

            if (++generatedCount > 100) {
                throw new IllegalStateException(
                        "Too many missed occurrences for schedule " + id);
            }

            LocalDate occurrenceDate = s.getNextRunDate();

            if ("INSPECTION".equals(s.getScheduleType())) {
                generateInspection(s, occurrenceDate);
            } else {
                generateCompliance(s, occurrenceDate);
            }

            s.setLastGeneratedDate(occurrenceDate);

            LocalDate next = nextDate(
                    occurrenceDate, s.getFrequency());

            if (s.getEndDate() != null && next.isAfter(s.getEndDate())) {
                s.setNextRunDate(next);
                s.setActive(false);
                break;
            }

            s.setNextRunDate(next);
        }

        scheduleRepository.save(s);
    }

    private void generateInspection(
            RecurringSchedule s,
            LocalDate occurrenceDate) {

        Inspection i = new Inspection();

        String code = "REC-" + s.getId() + "-"
                + occurrenceDate.toString().replace("-", "");

        if (inspectionRepository.existsByInspectionCode(code)) {
            return;
        }

        i.setInspectionCode(code);
        i.setTemplate(s.getTemplate());
        i.setSite(s.getSite());
        i.setAsset(s.getAsset());
        i.setInspector(s.getAssignedUser());
        i.setAssignedBy(s.getCreatedBy());
        i.setScheduledDate(occurrenceDate);
        i.setDueDate(occurrenceDate.plusDays(s.getDueDaysAfter()));
        i.setPriority(InspectionPriority.MEDIUM);
        i.setStatus(InspectionStatus.SCHEDULED);
        i.setRecurringSchedule(s);

        Inspection saved = inspectionRepository.save(i);

        notificationService.createNotification(
                s.getAssignedUser().getId(),
                NotificationType.INSPECTION_ASSIGNED,
                NotificationPriority.HIGH,
                "Recurring Inspection Assigned",
                "A recurring inspection " + saved.getInspectionCode()
                        + " has been scheduled for " + occurrenceDate,
                "INSPECTION",
                saved.getId(),
                "RECURRING_INSPECTION_" + s.getId() + "_" + occurrenceDate
        );
    }

    private void generateCompliance(
            RecurringSchedule s,
            LocalDate occurrenceDate) {

        ComplianceAssessment a = new ComplianceAssessment();

        a.setRequirement(s.getRequirement());
        a.setSite(s.getSite());
        a.setAssignedTo(s.getAssignedUser());
        a.setAssessmentDate(occurrenceDate);
        a.setDueDate(occurrenceDate.plusDays(s.getDueDaysAfter()));
        a.setStatus(ComplianceStatus.PENDING);
        a.setRecurringSchedule(s);

        ComplianceAssessment saved = assessmentRepository.save(a);

        notificationService.createNotification(
                s.getAssignedUser().getId(),
                NotificationType.COMPLIANCE_ASSIGNED,
                NotificationPriority.HIGH,
                "Recurring Compliance Assessment Assigned",
                "A recurring compliance assessment is scheduled for "
                        + occurrenceDate,
                "COMPLIANCE",
                saved.getId(),
                "RECURRING_COMPLIANCE_" + s.getId() + "_" + occurrenceDate
        );
    }
}