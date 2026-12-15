package com.rayandev.businesstrip.dtos.dashboardDto;

public record DashboardSummaryResponseDto(
        int year,
        Long totalEmployees,
        Long activeEmployees,
        Long inactiveEmployees,
        Long scheduledTrips,
        Long ongoingTrips,
        Long completedTrips,
        Long exhaustedAllowance,
        Long exceededAllowance
) {
}