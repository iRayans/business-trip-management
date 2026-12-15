package com.rayandev.businesstrip.repositories;

import com.rayandev.businesstrip.entites.BusinessTrip;
import com.rayandev.businesstrip.entites.Employee;
import com.rayandev.businesstrip.entites.EmployeeBusinessTripId;
import com.rayandev.businesstrip.entites.TripAssignment;
import com.rayandev.businesstrip.repositories.projections.AllowanceStatisticsProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface TripAssignmentRepository extends JpaRepository<TripAssignment, EmployeeBusinessTripId> {

    @Query("""
            SELECT e
            FROM TripAssignment t
            JOIN t.employee e
            WHERE t.businessTrip.id = :businessTripId
            """)
    List<Employee> findEmployeesByBusinessTripId(@Param("businessTripId") UUID businessTripId);

    @Query("""
            SELECT b
            FROM TripAssignment t
            JOIN t.businessTrip b
            WHERE t.employee.id = :employeeId
            """)
    Page<BusinessTrip> findBusinessTripsByEmployeeId(@Param("employeeId") UUID employeeId, Pageable pageable);


    @Query(value = """
            SELECT COALESCE(
                SUM(
                    LEAST(b.actual_end_date, :yearEnd)
                    - GREATEST(b.actual_start_date, :yearStart)
                    + 1
                ), 0
            )
            FROM business_trips b
            JOIN trip_assignments t ON t.business_trip_id = b.id
            WHERE b.status = 'COMPLETED'
              AND t.employee_id = :employeeId
              AND b.actual_start_date <= :yearEnd
              AND b.actual_end_date >= :yearStart
            """, nativeQuery = true)
    Long calculateConsumedDays(@Param("employeeId") UUID employeeId, @Param("yearStart") LocalDate yearStart, @Param("yearEnd") LocalDate yearEnd
    );


    @Query(value = """
            WITH employee_consumption AS (
                SELECT
                    t.employee_id,
                    SUM(
                        LEAST(b.actual_end_date, :yearEnd)
                        - GREATEST(b.actual_start_date, :yearStart)
                        + 1
                    ) AS total_consumed_days
                FROM business_trips b
                JOIN trip_assignments t ON t.business_trip_id = b.id
                WHERE b.status = 'COMPLETED'
                  AND b.actual_start_date <= :yearEnd
                  AND b.actual_end_date >= :yearStart
                GROUP BY t.employee_id
            )
            SELECT
                COUNT(*) FILTER (
                    WHERE total_consumed_days = :annualAllowance
                ) AS "exhaustedAllowance",
                COUNT(*) FILTER (
                    WHERE total_consumed_days > :annualAllowance
                ) AS "exceededAllowance"
            FROM employee_consumption
            """, nativeQuery = true)
    AllowanceStatisticsProjection getAllowanceStatistics(
            @Param("yearStart") LocalDate yearStart,
            @Param("yearEnd") LocalDate yearEnd,
            @Param("annualAllowance") int annualAllowance
    );
}
