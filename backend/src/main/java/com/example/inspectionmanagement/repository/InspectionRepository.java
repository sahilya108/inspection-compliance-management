package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.Inspection;
import com.example.inspectionmanagement.enums.InspectionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InspectionRepository extends JpaRepository<Inspection, Long> {
    boolean existsByInspectionCode(String inspectionCode);
    List<Inspection> findBySiteId(Long siteId);
    List<Inspection> findByAssetId(Long assetId);
    List<Inspection> findByInspectorId(Long inspectorId);
    List<Inspection> findByStatus(InspectionStatus status);
    long countByStatus(InspectionStatus status);
    long countBySiteId(Long siteId);
    long countByAssetId(Long assetId);
}
