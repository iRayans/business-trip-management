package com.rayandev.businesstrip.repositories;

import com.rayandev.businesstrip.entites.Employee;
import com.rayandev.businesstrip.entites.EmployeeBusinessTripId;
import com.rayandev.businesstrip.entites.TripAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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
}
