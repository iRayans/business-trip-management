package com.rayandev.businesstrip.dtos.employeeDto.reports;

import com.rayandev.businesstrip.entites.enums.LocationTypeEnum;

import java.time.LocalDate;

public record TripReportDetailDto(
        String decision, String name, String destination,
        LocationTypeEnum type, LocalDate start, LocalDate end, long days
) {
}