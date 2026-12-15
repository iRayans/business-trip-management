package com.rayandev.businesstrip.repositories;

import com.rayandev.businesstrip.entites.Employee;
import com.rayandev.businesstrip.repositories.projections.EmployeeStatisticsProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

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
}
