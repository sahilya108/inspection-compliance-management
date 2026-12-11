package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.InspectionResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InspectionResultRepository
        extends JpaRepository<InspectionResult, Long> {

    List<InspectionResult> findByInspectionId(Long inspectionId);

    boolean existsByInspectionIdAndQuestionId(Long inspectionId, Long questionId);
}