package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.ComplianceAssessment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplianceAssessmentRepository
        extends JpaRepository<ComplianceAssessment, Long> {

    List<ComplianceAssessment> findBySiteId(Long siteId);

    List<ComplianceAssessment> findByAssignedToId(Long userId);

    List<ComplianceAssessment> findByRequirementId(Long requirementId);
}