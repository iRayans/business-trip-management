package com.rayandev.businesstrip.dtos;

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
