package com.rayandev.businesstrip.dtos.dashboardDto;

import java.util.UUID;

public record EmployeeAllowanceOverviewResponseDto(
        UUID employeeId,
        String employeeNumber,
        String firstName,
        String lastName,
        Boolean isActive,
        int year,
        int annualAllowance,
        Long consumedDays,
        Long remainingDays
) {
}