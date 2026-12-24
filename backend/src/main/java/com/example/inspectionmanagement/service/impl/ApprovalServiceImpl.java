package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.*;
import com.example.inspectionmanagement.enums.*;
import com.example.inspectionmanagement.exception.ResourceNotFoundException;
import com.example.inspectionmanagement.repository.*;
import com.example.inspectionmanagement.service.ApprovalService;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ApprovalServiceImpl implements ApprovalService {

    private final ApprovalRequestRepository approvalRepository;
    private final ApprovalHistoryRepository historyRepository;
    private final InspectionRepository inspectionRepository;
    private final CorrectiveActionRepository correctiveActionRepository;
    private final ComplianceAssessmentRepository complianceRepository;
    private final UserRepository userRepository;

    public ApprovalServiceImpl(
            ApprovalRequestRepository approvalRepository,
            ApprovalHistoryRepository historyRepository,
            InspectionRepository inspectionRepository,
            CorrectiveActionRepository correctiveActionRepository,
            ComplianceAssessmentRepository complianceRepository,
            UserRepository userRepository) {

        this.approvalRepository = approvalRepository;
        this.historyRepository = historyRepository;
        this.inspectionRepository = inspectionRepository;
        this.correctiveActionRepository = correctiveActionRepository;
        this.complianceRepository = complianceRepository;
        this.userRepository = userRepository;
    }

    private User currentUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    private ApprovalRequest findApproval(Long id) {
        return approvalRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Approval request not found"));
    }

    private boolean isReviewer(User user) {
        return user.getRole() == Role.SYSTEM_ADMIN
                || user.getRole() == Role.ORG_ADMIN
                || user.getRole() == Role.MANAGER;
    }

    private void requireReviewer(User user) {
        if (!isReviewer(user)) {
            throw new IllegalArgumentException(
                    "Only managers and administrators can review approvals");
        }
    }

    private void addHistory(
            ApprovalRequest request,
            User actor,
            ApprovalAction action,
            String remarks) {

        ApprovalHistory history = new ApprovalHistory();
        history.setApprovalRequest(request);
        history.setActor(actor);
        history.setAction(action);
        history.setRemarks(remarks);

        historyRepository.save(history);
    }

    private void validateSubmission(
            ApprovalModule module,
            Long referenceId,
            User user) {

        switch (module) {

            case INSPECTION_REPORT -> {
                Inspection inspection = inspectionRepository.findById(referenceId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Inspection not found"));

                if (!inspection.getInspector().getId().equals(user.getId())) {
                    throw new IllegalArgumentException(
                            "Only the assigned inspector can submit this inspection");
                }

                if (inspection.getStatus() != InspectionStatus.COMPLETED) {
                    throw new IllegalArgumentException(
                            "Inspection must be completed before submission");
                }
            }

            case CORRECTIVE_ACTION -> {
                CorrectiveAction action = correctiveActionRepository.findById(referenceId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Corrective action not found"));

                if (action.getAssignedTo() == null
                        || !action.getAssignedTo().equalsIgnoreCase(user.getEmail())) {
                    throw new IllegalArgumentException(
                            "Only the assigned user can submit this corrective action");
                }

                if (action.getStatus() != CorrectiveActionStatus.COMPLETED) {
                    throw new IllegalArgumentException(
                            "Corrective action must be completed before submission");
                }
            }

            case COMPLIANCE_ASSESSMENT -> {
                ComplianceAssessment assessment = complianceRepository.findById(referenceId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Compliance assessment not found"));

                if (!assessment.getAssignedTo().getId().equals(user.getId())) {
                    throw new IllegalArgumentException(
                            "Only the assigned user can submit this assessment");
                }

                if (assessment.getReviewedAt() != null) {
                    throw new IllegalArgumentException(
                            "This assessment has already been reviewed");
                }

                if (assessment.getStatus() != ComplianceStatus.COMPLIANT
                        && assessment.getStatus() != ComplianceStatus.NON_COMPLIANT
                        && assessment.getStatus() != ComplianceStatus.NOT_APPLICABLE) {
                    throw new IllegalArgumentException(
                            "Assessment must have a final status before submission");
                }
            }
        }
    }

    @Override
    public ApprovalResponse submit(ApprovalSubmitRequest request) {

        User user = currentUser();

        validateSubmission(request.module(), request.referenceId(), user);

        if (approvalRepository.existsByModuleAndReferenceIdAndStatus(
                request.module(),
                request.referenceId(),
                ApprovalStatus.PENDING)) {
            throw new IllegalArgumentException(
                    "An approval request is already pending for this record");
        }

        ApprovalRequest approval = new ApprovalRequest();
        approval.setModule(request.module());
        approval.setReferenceId(request.referenceId());
        approval.setSubmittedBy(user);
        approval.setStatus(ApprovalStatus.PENDING);
        approval.setSubmissionRemarks(request.remarks());
        approval.setSubmittedAt(LocalDateTime.now());

        ApprovalRequest saved = approvalRepository.save(approval);

        addHistory(saved, user, ApprovalAction.SUBMITTED, request.remarks());

        return ApprovalResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApprovalResponse> getPending() {

        requireReviewer(currentUser());

        return approvalRepository.findByStatusOrderBySubmittedAtAsc(
                        ApprovalStatus.PENDING)
                .stream()
                .map(ApprovalResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApprovalResponse> getMySubmissions() {

        User user = currentUser();

        return approvalRepository
                .findBySubmittedByIdOrderBySubmittedAtDesc(user.getId())
                .stream()
                .map(ApprovalResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ApprovalResponse getById(Long id) {

        User user = currentUser();
        ApprovalRequest approval = findApproval(id);

        if (!isReviewer(user)
                && !approval.getSubmittedBy().getId().equals(user.getId())) {
            throw new IllegalArgumentException(
                    "You cannot view this approval request");
        }

        return ApprovalResponse.from(approval);
    }

    private ApprovalResponse decide(
            Long id,
            ApprovalDecisionRequest request,
            ApprovalStatus status,
            ApprovalAction action) {

        User reviewer = currentUser();
        requireReviewer(reviewer);

        ApprovalRequest approval = findApproval(id);

        if (approval.getStatus() != ApprovalStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending requests can be reviewed");
        }

        if (approval.getSubmittedBy().getId().equals(reviewer.getId())) {
            throw new IllegalArgumentException(
                    "You cannot review your own submission");
        }

        approval.setStatus(status);
        approval.setReviewedBy(reviewer);
        approval.setReviewedAt(LocalDateTime.now());
        approval.setReviewRemarks(request.remarks());

        ApprovalRequest saved = approvalRepository.save(approval);

        addHistory(saved, reviewer, action, request.remarks());

        return ApprovalResponse.from(saved);
    }

    @Override
    public ApprovalResponse approve(
            Long id, ApprovalDecisionRequest request) {

        return decide(id, request,
                ApprovalStatus.APPROVED, ApprovalAction.APPROVED);
    }

    @Override
    public ApprovalResponse reject(
            Long id, ApprovalDecisionRequest request) {

        return decide(id, request,
                ApprovalStatus.REJECTED, ApprovalAction.REJECTED);
    }

    @Override
    public ApprovalResponse resubmit(
            Long id, ApprovalSubmitRequest request) {

        User user = currentUser();
        ApprovalRequest approval = findApproval(id);

        if (!approval.getSubmittedBy().getId().equals(user.getId())) {
            throw new IllegalArgumentException(
                    "Only the original submitter can resubmit");
        }

        if (approval.getStatus() != ApprovalStatus.REJECTED) {
            throw new IllegalArgumentException(
                    "Only rejected requests can be resubmitted");
        }

        if (request.module() != approval.getModule()
                || !request.referenceId().equals(approval.getReferenceId())) {
            throw new IllegalArgumentException(
                    "Module and reference ID cannot be changed");
        }

        validateSubmission(approval.getModule(), approval.getReferenceId(), user);

        approval.setStatus(ApprovalStatus.PENDING);
        approval.setSubmissionRemarks(request.remarks());
        approval.setReviewedBy(null);
        approval.setReviewedAt(null);
        approval.setReviewRemarks(null);
        approval.setSubmittedAt(LocalDateTime.now());
        approval.setRevisionNumber(approval.getRevisionNumber() + 1);

        ApprovalRequest saved = approvalRepository.save(approval);

        addHistory(saved, user, ApprovalAction.RESUBMITTED, request.remarks());

        return ApprovalResponse.from(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApprovalHistoryResponse> getHistory(Long id) {

        getById(id);

        return historyRepository
                .findByApprovalRequestIdOrderByCreatedAtAsc(id)
                .stream()
                .map(ApprovalHistoryResponse::from)
                .toList();
    }
}