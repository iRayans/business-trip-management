package com.rayandev.businesstrip.repositories;

import com.rayandev.businesstrip.entites.Employee;
import com.rayandev.businesstrip.entites.enums.EmployeeTypeEnum;
import com.rayandev.businesstrip.repositories.projections.EmployeeAllowanceOverviewProjection;
import com.rayandev.businesstrip.repositories.projections.EmployeeStatisticsProjection;
import com.rayandev.businesstrip.repositories.projections.EmployeeTripReportProjection;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    boolean existsByEmployeeNumber(String employeeNumber);

    @Query(value = """
            SELECT
                COUNT(*) AS "totalEmployees",
                COUNT(*) FILTER (WHERE is_active) AS "activeEmployees",
                COUNT(*) FILTER (WHERE NOT is_active) AS "inactiveEmployees"
            FROM employees""",
            nativeQuery = true
    )
    EmployeeStatisticsProjection getEmployeeStatistics();

    @Query(value = """
            SELECT
                e.id AS "employeeId",
                e.employee_number AS "employeeNumber",
                e.first_name AS "firstName",
                e.last_name AS "lastName",
                e.is_active AS "isActive",
                COALESCE(
                    SUM(
                        LEAST(b.actual_end_date, :yearEnd)
                        - GREATEST(b.actual_start_date, :yearStart)
                        + 1
                    ) FILTER (WHERE b.id IS NOT NULL), 0
                ) AS "consumedDays"
            FROM employees e
            LEFT JOIN trip_assignments t ON t.employee_id = e.id
            LEFT JOIN business_trips b ON b.id = t.business_trip_id
                AND b.status = 'COMPLETED'
                AND b.actual_start_date <= :yearEnd
                AND b.actual_end_date >= :yearStart
            GROUP BY e.id, e.employee_number,
                     e.first_name, e.last_name, e.is_active
            ORDER BY e.employee_number
            """,
            countQuery = """
                    SELECT COUNT(*) FROM employees
                    """,
            nativeQuery = true)
    Page<EmployeeAllowanceOverviewProjection> getEmployeesAllowanceOverview(
            @Param("yearStart") LocalDate yearStart,
            @Param("yearEnd") LocalDate yearEnd,
            Pageable pageable
    );

    @Query("""
            SELECT e
            FROM Employee e
            WHERE LOWER(e.firstName)
                LIKE LOWER(CONCAT('%', :search, '%'))
            """)
    Page<Employee> searchEmployees(
            @Param("search") String search,
            Pageable pageable
    );


    @Query(value = """
            SELECT e.id AS "employeeId", e.employee_number AS "employeeNumber",
                   e.first_name AS "firstName", e.last_name AS "lastName",
                   t.decision_number AS "decisionNumber", t.name AS "tripName",
                   t.destination AS "destination", t.type AS "tripType",
                   t.actual_start_date AS "actualStartDate",
                   t.actual_end_date AS "actualEndDate"
            FROM employees e
            LEFT JOIN (
                SELECT a.employee_id, b.decision_number, b.name, b.destination,
                       b.type, b.actual_start_date, b.actual_end_date
                FROM trip_assignments a
                JOIN business_trips b ON b.id = a.business_trip_id
                WHERE b.status = 'COMPLETED'
                  AND b.actual_start_date <= :periodEnd
                  AND b.actual_end_date >= :periodStart
            ) t ON t.employee_id = e.id
            WHERE e.id IN (:ids)
            ORDER BY e.id, t.actual_start_date, t.decision_number
            """, nativeQuery = true)
    List<EmployeeTripReportProjection> findEmployeeTripReport(
            @Param("ids") List<UUID> ids,
            @Param("periodStart") LocalDate periodStart,
            @Param("periodEnd") LocalDate periodEnd);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Employee e where e.id = :id")
    Optional<Employee> findForOvertime(@Param("id") UUID id);

    @Query("""
            select e from Employee e
            where e.employeeType = :type
              and (lower(concat(e.firstName, ' ', e.lastName)) like lower(concat('%', :term, '%'))
                   or lower(e.employeeNumber) like lower(concat('%', :term, '%')))
            order by e.firstName, e.lastName, e.employeeNumber
            """)
    Page<Employee> findOvertimeCandidates(@Param("type") EmployeeTypeEnum type,
                                          @Param("term") String term, Pageable pageable);

    @Query(value = """
            WITH classified_employees AS (
                SELECT
                    e.is_active,
                    CASE
                        WHEN NOT e.is_active THEN 'INACTIVE'
            
                        WHEN EXISTS (
                            SELECT 1
                            FROM trip_assignments ta
                            JOIN business_trips bt ON bt.id = ta.business_trip_id
                            WHERE ta.employee_id = e.id
                              AND bt.status = 'IN_PROGRESS'
                              AND bt.actual_start_date <= :today
                        ) THEN 'ON_TRIP'
            
                        WHEN EXISTS (
                            SELECT 1
                            FROM employee_leaves el
                            WHERE el.employee_id = e.id
                              AND :today BETWEEN el.start_date AND el.end_date
                        ) THEN 'ON_LEAVE'
            
                        ELSE 'AVAILABLE'
                    END AS availability
            
                FROM employees e
            )
            SELECT
                COUNT(*) AS "totalEmployees",
                COUNT(*) FILTER (WHERE is_active) AS "activeEmployees",
                COUNT(*) FILTER (WHERE NOT is_active) AS "inactiveEmployees",
                COUNT(*) FILTER (WHERE availability = 'AVAILABLE') AS "availableEmployees",
                COUNT(*) FILTER (WHERE availability = 'ON_LEAVE') AS "employeesOnLeave",
                COUNT(*) FILTER (WHERE availability = 'ON_TRIP') AS "employeesOnTrip"
            FROM classified_employees
            """, nativeQuery = true)
    EmployeeStatisticsProjection getEmployeeStatistics(@Param("today") LocalDate today);
}
