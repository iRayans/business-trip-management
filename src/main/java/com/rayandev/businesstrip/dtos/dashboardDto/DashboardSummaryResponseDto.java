package com.rayandev.businesstrip.dtos.dashboardDto;

public record DashboardSummaryResponseDto(
        int year,
        Long totalEmployees,
        Long activeEmployees,
        Long inactiveEmployees,
        Long availableEmployees,
        Long employeesOnLeave,
        Long employeesOnTrip,
        Long scheduledTrips,
        Long ongoingTrips,
        Long completedTrips,
        Long exhaustedAllowance,
        Long exceededAllowance
) {
}