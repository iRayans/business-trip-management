package com.rayandev.businesstrip.repositories;

import com.rayandev.businesstrip.entites.EmployeeLeave;
import com.rayandev.businesstrip.repositories.projections.EmployeeLeaveSummaryProjection;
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

    @Query(value = """
            WITH clipped AS (
                SELECT id, leave_type,
                       GREATEST(start_date, :yearStart) AS first_day,
                       LEAST(end_date, :cutoff) AS last_day
                FROM employee_leaves
                WHERE employee_id = :employeeId
                  AND start_date <= :cutoff
                  AND end_date >= :yearStart
            )
            SELECT leave_type AS "leaveType",
                   COUNT(DISTINCT id) AS "recordCount",
                   COUNT(*) AS "recordedDays",
                   COUNT(DISTINCT first_day + d.n) AS "uniqueDays"
            FROM clipped
            CROSS JOIN LATERAL generate_series(0, last_day - first_day) AS d(n)
            GROUP BY ROLLUP (leave_type)
            """, nativeQuery = true)
    List<EmployeeLeaveSummaryProjection> getEmployeeLeaveSummary(
            @Param("employeeId") UUID employeeId,
            @Param("yearStart") LocalDate yearStart,
            @Param("cutoff") LocalDate cutoff);
}