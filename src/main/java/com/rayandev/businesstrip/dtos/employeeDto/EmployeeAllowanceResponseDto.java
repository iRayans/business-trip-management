package com.rayandev.businesstrip.dtos.employeeDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeAllowanceResponseDto {
    private UUID employeeId;
    private int year;
    private int annualAllowance;
    private Long consumedDays;
    private Long remainingDays;
}
