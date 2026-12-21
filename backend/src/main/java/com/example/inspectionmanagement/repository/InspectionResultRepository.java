package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.InspectionResult;
import com.example.inspectionmanagement.enums.InspectionResultStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InspectionResultRepository extends JpaRepository<InspectionResult, Long> {
    List<InspectionResult> findByInspectionId(Long inspectionId);
    boolean existsByInspectionIdAndQuestionId(Long inspectionId, Long questionId);
    long countByResultStatus(InspectionResultStatus resultStatus);
    long countByInspectionSiteIdAndResultStatus(Long siteId, InspectionResultStatus resultStatus);
    long countByInspectionAssetIdAndResultStatus(Long assetId, InspectionResultStatus resultStatus);
}
