package com.rayandev.businesstrip.dtos.employeeDto.reports;

import com.rayandev.businesstrip.entites.enums.BusinessTripTypeEnum;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record EmployeeTripReportRequestDto(
        @NotEmpty List<@NotNull UUID>
        employeeIds,
        @Min(1)
        @Max(9999)
        Integer year,
        BusinessTripTypeEnum type
) {
}
