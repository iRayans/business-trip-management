package com.rayandev.businesstrip.repositories;

import com.rayandev.businesstrip.entites.Employee;
import com.rayandev.businesstrip.repositories.projections.EmployeeAllowanceOverviewProjection;
import com.rayandev.businesstrip.repositories.projections.EmployeeStatisticsProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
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
}
