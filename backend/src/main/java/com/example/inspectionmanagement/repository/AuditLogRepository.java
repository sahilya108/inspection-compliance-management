package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AuditLogRepository
        extends JpaRepository<AuditLog, Long> {

    @Query("""
        SELECT a FROM AuditLog a
        WHERE (:actorEmail IS NULL OR
               LOWER(a.actorEmail) LIKE LOWER(CONCAT('%', :actorEmail, '%')))
        AND (:module IS NULL OR
             LOWER(a.module) = LOWER(:module))
        AND (:action IS NULL OR
             LOWER(a.action) = LOWER(:action))
        AND (:fromDate IS NULL OR a.createdAt >= :fromDate)
        AND (:toDate IS NULL OR a.createdAt < :toDate)
        ORDER BY a.createdAt DESC
        """)
    Page<AuditLog> search(
            @Param("actorEmail") String actorEmail,
            @Param("module") String module,
            @Param("action") String action,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable
    );
}