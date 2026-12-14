package com.rayandev.businesstrip.dtos.employeeDto;

import com.rayandev.businesstrip.dtos.businessTripDto.BusinessTripResponseDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeesAssignedToTripDto {
    private BusinessTripResponseDto businessTripResponseDto;
    private List<EmployeeResponseDto> employees;
}
