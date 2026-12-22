package com.example.inspectionmanagement.service;

import com.example.inspectionmanagement.dto.*;

import java.util.List;

public interface ComplianceService {

    ComplianceRequirementResponse createRequirement(
            ComplianceRequirementRequest request);

    List<ComplianceRequirementResponse> getAllRequirements();

    ComplianceRequirementResponse getRequirementById(Long id);

    ComplianceRequirementResponse updateRequirement(
            Long id, ComplianceRequirementRequest request);

    void deactivateRequirement(Long id);

    ComplianceAssessmentResponse createAssessment(
            ComplianceAssessmentRequest request);

    List<ComplianceAssessmentResponse> getAllAssessments();

    ComplianceAssessmentResponse getAssessmentById(Long id);

    List<ComplianceAssessmentResponse> getAssessmentsBySite(Long siteId);

    ComplianceAssessmentResponse updateAssessmentStatus(
            Long id, ComplianceStatusRequest request);

    ComplianceAssessmentResponse reviewAssessment(
            Long id, ComplianceReviewRequest request);
}