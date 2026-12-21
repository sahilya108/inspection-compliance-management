package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.CorrectiveAction;
import com.example.inspectionmanagement.enums.CorrectiveActionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CorrectiveActionRepository extends JpaRepository<CorrectiveAction, Long> {
    List<CorrectiveAction> findByInspectionResultInspectionId(Long inspectionId);
    List<CorrectiveAction> findByStatus(CorrectiveActionStatus status);
    long countByStatus(CorrectiveActionStatus status);
}
