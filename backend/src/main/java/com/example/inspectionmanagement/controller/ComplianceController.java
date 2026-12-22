package com.example.inspectionmanagement.controller;

import com.example.inspectionmanagement.dto.*;
import com.example.inspectionmanagement.service.ComplianceService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/compliance")
public class ComplianceController {

    private final ComplianceService service;

    public ComplianceController(ComplianceService service) {
        this.service = service;
    }

    // REQUIREMENTS

    @PostMapping("/requirements")
    public ResponseEntity<ComplianceRequirementResponse> createRequirement(
            @Valid @RequestBody ComplianceRequirementRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createRequirement(request));
    }

    @GetMapping("/requirements")
    public ResponseEntity<List<ComplianceRequirementResponse>> getAllRequirements() {

        return ResponseEntity.ok(service.getAllRequirements());
    }

    @GetMapping("/requirements/{id}")
    public ResponseEntity<ComplianceRequirementResponse> getRequirement(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.getRequirementById(id));
    }

    @PutMapping("/requirements/{id}")
    public ResponseEntity<ComplianceRequirementResponse> updateRequirement(
            @PathVariable Long id,
            @Valid @RequestBody ComplianceRequirementRequest request) {

        return ResponseEntity.ok(
                service.updateRequirement(id, request));
    }

    @PatchMapping("/requirements/{id}/deactivate")
    public ResponseEntity<Void> deactivateRequirement(
            @PathVariable Long id) {

        service.deactivateRequirement(id);

        return ResponseEntity.noContent().build();
    }

    // ASSESSMENTS

    @PostMapping("/assessments")
    public ResponseEntity<ComplianceAssessmentResponse> createAssessment(
            @Valid @RequestBody ComplianceAssessmentRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createAssessment(request));
    }

    @GetMapping("/assessments")
    public ResponseEntity<List<ComplianceAssessmentResponse>> getAllAssessments() {

        return ResponseEntity.ok(service.getAllAssessments());
    }

    @GetMapping("/assessments/{id}")
    public ResponseEntity<ComplianceAssessmentResponse> getAssessment(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.getAssessmentById(id));
    }

    @GetMapping("/assessments/site/{siteId}")
    public ResponseEntity<List<ComplianceAssessmentResponse>> getBySite(
            @PathVariable Long siteId) {

        return ResponseEntity.ok(
                service.getAssessmentsBySite(siteId));
    }

    @PatchMapping("/assessments/{id}/status")
    public ResponseEntity<ComplianceAssessmentResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ComplianceStatusRequest request) {

        return ResponseEntity.ok(
                service.updateAssessmentStatus(id, request));
    }

    @PatchMapping("/assessments/{id}/review")
    public ResponseEntity<ComplianceAssessmentResponse> reviewAssessment(
            @PathVariable Long id,
            @Valid @RequestBody ComplianceReviewRequest request) {

        return ResponseEntity.ok(
                service.reviewAssessment(id, request));
    }
}