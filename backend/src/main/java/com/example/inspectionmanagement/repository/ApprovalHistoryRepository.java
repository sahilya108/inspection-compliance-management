package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.ApprovalHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ApprovalHistoryRepository
        extends JpaRepository<ApprovalHistory, Long> {

    List<ApprovalHistory> findByApprovalRequestIdOrderByCreatedAtAsc(
            Long approvalRequestId
    );
}