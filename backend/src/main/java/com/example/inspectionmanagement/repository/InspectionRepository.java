package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.Inspection;
import com.example.inspectionmanagement.enums.InspectionStatus;
import com.example.inspectionmanagement.enums.AssignmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface InspectionRepository extends JpaRepository<Inspection, Long> {

    boolean existsByInspectionCode(String inspectionCode);

    List<Inspection> findBySiteId(Long siteId);

    List<Inspection> findByAssetId(Long assetId);

    List<Inspection> findByInspectorId(Long inspectorId);

    List<Inspection> findByInspectorIdOrderByScheduledDateAsc(Long inspectorId);

    List<Inspection> findByInspectorIdAndAssignmentStatus(
            Long inspectorId, AssignmentStatus assignmentStatus);

    List<Inspection> findBySiteIdAndInspectorId(
            Long siteId, Long inspectorId);

    List<Inspection> findByStatus(InspectionStatus status);

    List<Inspection> findByDueDateBeforeAndStatusNotIn(
            LocalDate date, List<InspectionStatus> excludedStatuses);

    long countByStatus(InspectionStatus status);

    long countBySiteId(Long siteId);

    long countByAssetId(Long assetId);
}