package com.example.inspectionmanagement.repository;

import com.example.inspectionmanagement.entity.RecurringSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface RecurringScheduleRepository
        extends JpaRepository<RecurringSchedule, Long> {

    List<RecurringSchedule> findByActiveOrderByNextRunDateAsc(
            boolean active
    );

    List<RecurringSchedule> findByScheduleTypeAndActive(
            String scheduleType, boolean active
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s FROM RecurringSchedule s
        WHERE s.id = :id
    """)
    Optional<RecurringSchedule> findByIdForUpdate(
            @Param("id") Long id
    );

    @Query("""
        SELECT s FROM RecurringSchedule s
        WHERE s.active = true
        AND s.nextRunDate <= :today
        AND (s.endDate IS NULL OR s.nextRunDate <= s.endDate)
        ORDER BY s.nextRunDate ASC
    """)
    List<RecurringSchedule> findDueSchedules(
            @Param("today") LocalDate today
    );
}