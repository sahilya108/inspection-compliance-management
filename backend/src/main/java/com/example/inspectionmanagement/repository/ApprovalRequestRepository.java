package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.ApprovalRequest;
import com.example.inspectionmanagement.enums.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ApprovalRequestRepository
        extends JpaRepository<ApprovalRequest, Long> {

    boolean existsByModuleAndReferenceIdAndStatus(
            ApprovalModule module,
            Long referenceId,
            ApprovalStatus status
    );

    List<ApprovalRequest> findByStatusOrderBySubmittedAtAsc(
            ApprovalStatus status
    );

    List<ApprovalRequest> findBySubmittedByIdOrderBySubmittedAtDesc(
            Long userId
    );

    Optional<ApprovalRequest> findTopByModuleAndReferenceIdOrderByRevisionNumberDesc(
            ApprovalModule module, Long referenceId
    );
}