package com.rayandev.businesstrip.repositories;

import com.rayandev.businesstrip.entites.BusinessTrip;
import com.rayandev.businesstrip.entites.enums.BusinessTripTypeEnum;
import com.rayandev.businesstrip.repositories.projections.TripStatisticsProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface BusinessTripRepository extends JpaRepository<BusinessTrip, UUID> {
    @Query(value = """
            SELECT
                COUNT(*) FILTER (WHERE status = 'SCHEDULED') AS "scheduledTrips",
                COUNT(*) FILTER (WHERE status = 'IN_PROGRESS') AS "ongoingTrips",
                COUNT(*) FILTER (WHERE status = 'COMPLETED') AS "completedTrips"
            FROM business_trips
            WHERE created_at >= :yearStart
              AND created_at < :nextYearStart
            """, nativeQuery = true)
    TripStatisticsProjection getTripStatistics(
            @Param("yearStart") Instant yearStart,
            @Param("nextYearStart") Instant nextYearStart
    );

    boolean existsByDecisionNumber(String decisionNumber);

    @Query("""
            SELECT b
            FROM BusinessTrip b
            WHERE (
                LOWER(b.name) LIKE LOWER(CONCAT('%', :search, '%'))
                OR LOWER(b.destination) LIKE LOWER(CONCAT('%', :search, '%'))
            )
            AND (:type IS NULL OR b.type = :type)
            """)
    Page<BusinessTrip> searchBusinessTrips(
            @Param("search") String search,
            @Param("type") BusinessTripTypeEnum type,
            Pageable pageable
    );

    @Query(value = """
            SELECT EXISTS (
                SELECT 1
                FROM trip_assignments t
                JOIN business_trips b ON b.id = t.business_trip_id
                WHERE b.status = 'IN_PROGRESS'
                AND t.employee_id IN (
                    SELECT employee_id
                    FROM trip_assignments
                    WHERE business_trip_id = :businessTripId
                )
                AND t.business_trip_id <> :businessTripId
            )
            """, nativeQuery = true)
    boolean existsConflictingOngoingTrip(
            @Param("businessTripId") UUID businessTripId
    );
}
