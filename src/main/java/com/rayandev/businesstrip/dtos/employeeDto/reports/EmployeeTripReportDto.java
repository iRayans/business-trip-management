package com.rayandev.businesstrip.dtos.employeeDto.reports;

import java.util.List;
import java.util.Map;

public record EmployeeTripReportDto(
        String number, String name, List<TripReportDetailDto> trips,
        long displayedDays, Map<Integer, Long> annualUsage,
        Map<Integer, Long> remaining
) {
}