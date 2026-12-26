package com.rayandev.businesstrip.dtos.leaveDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OtherEmployeesOnLeaveResponseDto {

    private long employeeCount;
    private List<EmployeeLeaveResponseDto> leaves;
}
