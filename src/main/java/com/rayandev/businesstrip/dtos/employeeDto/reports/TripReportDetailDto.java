package com.rayandev.businesstrip.dtos.employeeDto.reports;

import com.rayandev.businesstrip.entites.enums.BusinessTripTypeEnum;

import java.time.LocalDate;

public record TripReportDetailDto(
        String decision, String name, String destination,
        BusinessTripTypeEnum type, LocalDate start, LocalDate end, long days
) {
}