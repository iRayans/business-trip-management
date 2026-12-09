package com.rayandev.businesstrip.services;

import com.rayandev.businesstrip.dtos.CreateEmployeeRequestDto;
import com.rayandev.businesstrip.dtos.EmployeeResponseDto;
import com.rayandev.businesstrip.dtos.UpdateEmployeeRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface EmployeeService {

    EmployeeResponseDto createEmployee(CreateEmployeeRequestDto employeeDto);

    Page<EmployeeResponseDto> getEmployees(Pageable pageable);

    EmployeeResponseDto getEmployee(UUID id);

    EmployeeResponseDto updateEmployee(UUID id, UpdateEmployeeRequestDto employeeDto);
}
