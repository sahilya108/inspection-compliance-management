package com.example.inspectionmanagement.service.impl;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.entity.*;
import com.example.inspectionmanagement.enums.*;
import com.example.inspectionmanagement.exception.*;
import com.example.inspectionmanagement.repository.*;
import com.example.inspectionmanagement.service.CorrectiveActionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class CorrectiveActionServiceImpl implements CorrectiveActionService {

    private final CorrectiveActionRepository actionRepository;
    private final InspectionResultRepository resultRepository;

    public CorrectiveActionServiceImpl(
            CorrectiveActionRepository actionRepository,
            InspectionResultRepository resultRepository) {
        this.actionRepository = actionRepository;
        this.resultRepository = resultRepository;
    }

    @Override
    public CorrectiveActionResponse create(CorrectiveActionRequest r) {
        InspectionResult result = resultRepository.findById(r.inspectionResultId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Inspection result not found"));

        if (result.getResultStatus() != InspectionResultStatus.FAIL) {
            throw new IllegalArgumentException(
                    "Corrective action can only be created for failed results");
        }

        CorrectiveAction a = new CorrectiveAction();
        a.setInspectionResult(result);
        a.setActionTitle(r.actionTitle());
        a.setDescription(r.description());
        a.setAssignedTo(r.assignedTo());
        a.setDueDate(r.dueDate());
        a.setPriority(r.priority() == null ? InspectionPriority.MEDIUM : r.priority());

        return CorrectiveActionResponse.from(actionRepository.save(a));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorrectiveActionResponse> getAll() {
        return actionRepository.findAll().stream()
                .map(CorrectiveActionResponse::from).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorrectiveActionResponse> getByInspection(Long inspectionId) {
        return actionRepository.findByInspectionResultInspectionId(inspectionId)
                .stream().map(CorrectiveActionResponse::from).toList();
    }

    @Override
    public CorrectiveActionResponse updateStatus(
            Long id, CorrectiveActionStatus status) {
        CorrectiveAction a = actionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Corrective action not found: " + id));

        a.setStatus(status);

        if (status == CorrectiveActionStatus.COMPLETED) {
            a.setCompletedDate(LocalDate.now());
        } else {
            a.setCompletedDate(null);
        }

        if (status == CorrectiveActionStatus.OPEN
                || status == CorrectiveActionStatus.IN_PROGRESS) {
            if (a.getDueDate().isBefore(LocalDate.now())) {
                a.setStatus(CorrectiveActionStatus.OVERDUE);
            }
        }

        return CorrectiveActionResponse.from(actionRepository.save(a));
    }
}