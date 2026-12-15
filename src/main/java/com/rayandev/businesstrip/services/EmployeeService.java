package com.rayandev.businesstrip.services;

import com.rayandev.businesstrip.dtos.employeeDto.CreateEmployeeRequestDto;
import com.rayandev.businesstrip.dtos.employeeDto.EmployeeResponseDto;
import com.rayandev.businesstrip.dtos.employeeDto.UpdateEmployeeRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface EmployeeService {

    EmployeeResponseDto createEmployee(CreateEmployeeRequestDto employeeDto);

    Page<EmployeeResponseDto> getEmployees(String search, Pageable pageable);

    EmployeeResponseDto getEmployee(UUID id);

    EmployeeResponseDto updateEmployee(UUID id, UpdateEmployeeRequestDto employeeDto);


}
