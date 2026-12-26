package com.rayandev.businesstrip.repositories;

import com.rayandev.businesstrip.entites.EmployeeLeave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface EmployeeLeaveRepository extends JpaRepository<EmployeeLeave, UUID> {
    @Query("""
            SELECT el
            FROM EmployeeLeave el
            WHERE el.employee.id = :employeeId
            AND el.startDate <= :endDate
            AND el.endDate >= :startDate
            AND (:excludeLeaveId IS NULL OR el.id <> :excludeLeaveId)
            """)
    List<EmployeeLeave> findOverlappingLeaves(
            @Param("employeeId") UUID employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            UUID excludeLeaveId
    );

    @Query("""
            SELECT el
            FROM EmployeeLeave el
            JOIN FETCH el.employee
            WHERE el.employee.id <> :employeeId
            AND el.startDate <= :endDate
            AND el.endDate >= :startDate
            ORDER BY el.startDate
            """)
    List<EmployeeLeave> findOtherEmployeesOnLeave(
            @Param("employeeId") UUID employeeId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );

    @Query("""
            SELECT el
            FROM EmployeeLeave el
            JOIN FETCH el.employee
            WHERE el.startDate <= :endDate
            AND el.endDate >= :startDate
            ORDER BY el.startDate
            """)
    List<EmployeeLeave> findLeavesByPeriod(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate
    );
}