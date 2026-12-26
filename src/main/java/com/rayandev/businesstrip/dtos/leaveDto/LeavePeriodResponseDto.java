package com.rayandev.businesstrip.dtos.leaveDto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class LeavePeriodResponseDto {

    private long employeeCount;
    private List<EmployeeLeaveResponseDto> leaves;
}