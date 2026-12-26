package com.rayandev.businesstrip.repositories;

import com.rayandev.businesstrip.entites.OvertimeEntry;
import com.rayandev.businesstrip.repositories.projections.MonthlyOvertimeUsageProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface OvertimeRepository extends JpaRepository<OvertimeEntry, UUID> {
    @EntityGraph(attributePaths = "employee")
    @Query("""
            select o from OvertimeEntry o join o.employee e
            where o.overtimeMonth between :start and :end
              and (:monthNumber = 0 or month(o.overtimeMonth) = :monthNumber)
              and (lower(concat(e.firstName, ' ', e.lastName)) like lower(concat('%', :term, '%'))
                   or lower(e.employeeNumber) like lower(concat('%', :term, '%')))
            order by o.overtimeMonth desc, o.createdAt desc, o.id
            """)
    Page<OvertimeEntry> search(@Param("term") String term, @Param("start") LocalDate start,
                               @Param("end") LocalDate end, @Param("monthNumber") int monthNumber,
                               Pageable pageable);

    List<OvertimeEntry> findByEmployee_IdAndOvertimeMonthIn(UUID employeeId, List<LocalDate> months);

    @Query("""
            select o.overtimeMonth as overtimeMonth, count(o) as usedSeats
            from OvertimeEntry o
            where o.overtimeMonth between :startDate and :endDate
            group by o.overtimeMonth
            order by o.overtimeMonth
            """)
    List<MonthlyOvertimeUsageProjection> countUsageByMonth(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query("""
            SELECT o
            FROM OvertimeEntry o
            WHERE o.employee.id = :employeeId
            AND o.overtimeMonth BETWEEN :startMonth AND :endMonth
            """)
    List<OvertimeEntry> findConflictingOvertime(
            @Param("employeeId") UUID employeeId,
            @Param("startMonth") LocalDate startMonth,
            @Param("endMonth") LocalDate endMonth
    );
}
