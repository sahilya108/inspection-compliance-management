package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.ComplianceRequirement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ComplianceRequirementRepository
        extends JpaRepository<ComplianceRequirement, Long> {

    boolean existsByRequirementCode(String requirementCode);

    boolean existsByRequirementCodeAndIdNot(
            String requirementCode, Long id);

    Optional<ComplianceRequirement> findByRequirementCode(
            String requirementCode);
}