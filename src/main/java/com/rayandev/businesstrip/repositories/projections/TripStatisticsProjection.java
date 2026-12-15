package com.rayandev.businesstrip.repositories.projections;

public interface TripStatisticsProjection {
    Long getScheduledTrips();

    Long getOngoingTrips();

    Long getCompletedTrips();
}
