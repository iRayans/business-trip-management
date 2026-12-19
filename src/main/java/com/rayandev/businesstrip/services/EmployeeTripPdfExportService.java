package com.rayandev.businesstrip.services;

import com.rayandev.businesstrip.dtos.employeeDto.reports.EmployeeTripReportRequestDto;

public interface EmployeeTripPdfExportService {

    byte[] export(EmployeeTripReportRequestDto request);

}
