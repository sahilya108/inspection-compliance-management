package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.*;
import com.example.inspectionmanagement.enums.ComplianceStatus;
import com.example.inspectionmanagement.exception.*;
import com.example.inspectionmanagement.repository.*;
import com.example.inspectionmanagement.service.ComplianceService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ComplianceServiceImpl implements ComplianceService {

    private final ComplianceRequirementRepository requirementRepository;
    private final ComplianceAssessmentRepository assessmentRepository;
    private final SiteRepository siteRepository;
    private final UserRepository userRepository;

    public ComplianceServiceImpl(
            ComplianceRequirementRepository requirementRepository,
            ComplianceAssessmentRepository assessmentRepository,
            SiteRepository siteRepository,
            UserRepository userRepository) {

        this.requirementRepository = requirementRepository;
        this.assessmentRepository = assessmentRepository;
        this.siteRepository = siteRepository;
        this.userRepository = userRepository;
    }

    // REQUIREMENT MANAGEMENT

    @Override
    public ComplianceRequirementResponse createRequirement(
            ComplianceRequirementRequest r) {

        if (requirementRepository.existsByRequirementCode(
                r.requirementCode())) {
            throw new DuplicateResourceException(
                    "Requirement code already exists");
        }

        ComplianceRequirement requirement =
                new ComplianceRequirement();

        mapRequirement(r, requirement);

        return ComplianceRequirementResponse.from(
                requirementRepository.save(requirement));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplianceRequirementResponse> getAllRequirements() {

        return requirementRepository.findAll()
                .stream()
                .map(ComplianceRequirementResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ComplianceRequirementResponse getRequirementById(Long id) {

        return ComplianceRequirementResponse.from(
                findRequirement(id));
    }

    @Override
    public ComplianceRequirementResponse updateRequirement(
            Long id, ComplianceRequirementRequest r) {

        ComplianceRequirement requirement = findRequirement(id);

        if (requirementRepository.existsByRequirementCodeAndIdNot(
                r.requirementCode(), id)) {
            throw new DuplicateResourceException(
                    "Requirement code already exists");
        }

        mapRequirement(r, requirement);

        return ComplianceRequirementResponse.from(
                requirementRepository.save(requirement));
    }

    @Override
    public void deactivateRequirement(Long id) {

        ComplianceRequirement requirement = findRequirement(id);

        requirement.setActive(false);

        requirementRepository.save(requirement);
    }

    // ASSESSMENT MANAGEMENT

    @Override
    public ComplianceAssessmentResponse createAssessment(
            ComplianceAssessmentRequest r) {

        ComplianceRequirement requirement = findRequirement(
                r.requirementId());

        if (!requirement.isActive()) {
            throw new IllegalArgumentException(
                    "Compliance requirement is inactive");
        }

        Site site = siteRepository.findById(r.siteId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Site not found"));

        if (!site.isActive()) {
            throw new IllegalArgumentException(
                    "Site must be active");
        }

        User assignedTo = userRepository.findById(r.assignedTo())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Assigned user not found"));

        if (r.dueDate().isBefore(r.assessmentDate())) {
            throw new IllegalArgumentException(
                    "Due date cannot be before assessment date");
        }

        ComplianceAssessment assessment =
                new ComplianceAssessment();

        assessment.setRequirement(requirement);
        assessment.setSite(site);
        assessment.setAssignedTo(assignedTo);
        assessment.setAssessmentDate(r.assessmentDate());
        assessment.setDueDate(r.dueDate());
        assessment.setRemarks(r.remarks());
        assessment.setStatus(ComplianceStatus.PENDING);

        return ComplianceAssessmentResponse.from(
                assessmentRepository.save(assessment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplianceAssessmentResponse> getAllAssessments() {

        return assessmentRepository.findAll()
                .stream()
                .map(ComplianceAssessmentResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ComplianceAssessmentResponse getAssessmentById(Long id) {

        return ComplianceAssessmentResponse.from(
                findAssessment(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ComplianceAssessmentResponse> getAssessmentsBySite(
            Long siteId) {

        if (!siteRepository.existsById(siteId)) {
            throw new ResourceNotFoundException("Site not found");
        }

        return assessmentRepository.findBySiteId(siteId)
                .stream()
                .map(ComplianceAssessmentResponse::from)
                .toList();
    }

    // UPDATE COMPLIANCE STATUS

    @Override
    public ComplianceAssessmentResponse updateAssessmentStatus(
            Long id, ComplianceStatusRequest r) {

        ComplianceAssessment assessment = findAssessment(id);

        if (assessment.getReviewedAt() != null) {
            throw new IllegalArgumentException(
                    "Reviewed assessment cannot be modified");
        }

        if (r.status() == ComplianceStatus.UNDER_REVIEW) {
            throw new IllegalArgumentException(
                    "Use the review API to mark assessment as UNDER_REVIEW");
        }

        if (r.status() == ComplianceStatus.NON_COMPLIANT
                && (r.evidenceReference() == null
                || r.evidenceReference().isBlank())) {

            throw new IllegalArgumentException(
                    "Evidence reference is required for NON_COMPLIANT status");
        }

        assessment.setStatus(r.status());
        assessment.setRemarks(r.remarks());
        assessment.setEvidenceReference(r.evidenceReference());

        return ComplianceAssessmentResponse.from(
                assessmentRepository.save(assessment));
    }

    // REVIEW ASSESSMENT

    @Override
    public ComplianceAssessmentResponse reviewAssessment(
            Long id, ComplianceReviewRequest r) {

        ComplianceAssessment assessment = findAssessment(id);

        if (assessment.getReviewedAt() != null) {
            throw new IllegalArgumentException(
                    "Assessment already reviewed");
        }

        if (assessment.getStatus() != ComplianceStatus.COMPLIANT
                && assessment.getStatus() != ComplianceStatus.NON_COMPLIANT
                && assessment.getStatus() != ComplianceStatus.NOT_APPLICABLE) {

            throw new IllegalArgumentException(
                    "Assessment must have a final status before review");
        }

        User reviewer = userRepository.findById(r.reviewerId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Reviewer not found"));

        assessment.setReviewedBy(reviewer);
        assessment.setReviewedAt(LocalDateTime.now());

        if (r.reviewRemarks() != null
                && !r.reviewRemarks().isBlank()) {

            assessment.setRemarks(
                    assessment.getRemarks() == null
                            ? r.reviewRemarks()
                            : assessment.getRemarks()
                            + "\nReview: " + r.reviewRemarks()
            );
        }

        return ComplianceAssessmentResponse.from(
                assessmentRepository.save(assessment));
    }

    // HELPER METHODS

    private ComplianceRequirement findRequirement(Long id) {

        return requirementRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Compliance requirement not found: " + id));
    }

    private ComplianceAssessment findAssessment(Long id) {

        return assessmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Compliance assessment not found: " + id));
    }

    private void mapRequirement(
            ComplianceRequirementRequest r,
            ComplianceRequirement requirement) {

        requirement.setRequirementCode(r.requirementCode());
        requirement.setRequirementTitle(r.requirementTitle());
        requirement.setDescription(r.description());
        requirement.setCategory(r.category());
        requirement.setRegulatoryReference(r.regulatoryReference());
        requirement.setRiskLevel(r.riskLevel());
        requirement.setFrequency(r.frequency());
    }
}