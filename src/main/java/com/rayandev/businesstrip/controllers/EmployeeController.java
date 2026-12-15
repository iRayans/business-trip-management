package com.rayandev.businesstrip.controllers;

import com.rayandev.businesstrip.dtos.dashboardDto.EmployeeAllowanceOverviewResponseDto;
import com.rayandev.businesstrip.dtos.employeeDto.*;
import com.rayandev.businesstrip.services.EmployeeService;
import com.rayandev.businesstrip.services.impls.EmployeeAllowanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final EmployeeAllowanceService employeeAllowanceService;

    @PostMapping
    public ResponseEntity<EmployeeResponseDto> createEmployee(@Valid @RequestBody CreateEmployeeRequestDto createEmployeeRequestDto) {
        EmployeeResponseDto employee = employeeService.createEmployee(createEmployeeRequestDto);

        return new ResponseEntity<>(employee, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<EmployeeResponseDto>> getEmployees(Pageable pageable, @RequestParam(required = false) String search) {
        return ResponseEntity.ok(employeeService.getEmployees(search, pageable));
    }

    @GetMapping("/{empId}")
    public ResponseEntity<EmployeeResponseDto> getEmployee(@PathVariable UUID empId) {
        return ResponseEntity.ok(employeeService.getEmployee(empId));
    }

    @PutMapping("/{empId}")
    public ResponseEntity<EmployeeResponseDto> updateEmployee(@Valid @RequestBody UpdateEmployeeRequestDto requestDto, @PathVariable UUID empId) {
        return ResponseEntity.ok(employeeService.updateEmployee(empId, requestDto));
    }


    @GetMapping("/{employeeId}/allowance")
    public ResponseEntity<EmployeeAllowanceResponseDto> getEmployeeAllwoance(@PathVariable UUID employeeId, @RequestParam(required = false) Integer year) {
        if (year == null) {
            return ResponseEntity.ok(
                    employeeAllowanceService.getAnnualAllowance(employeeId)
            );
        }

        return ResponseEntity.ok(
                employeeAllowanceService.getAnnualAllowance(employeeId, year)
        );
    }

    @GetMapping("/{employeeId}/trips")
    public ResponseEntity<EmployeeTripHistoryResponseDto> getEmployeeTripHistory(
            @PathVariable UUID employeeId,
            Pageable pageable) {

        return ResponseEntity.ok(
                employeeAllowanceService.getEmployeeAllowanceHistory(
                        employeeId, pageable)
        );
    }

    @GetMapping("/allowances")
    public ResponseEntity<Page<EmployeeAllowanceOverviewResponseDto>> getEmployeesAllowanceOverview(
            @RequestParam(required = false) Integer year,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                employeeAllowanceService.getEmployeesAllowanceOverview(
                        year, pageable
                )
        );
    }
}
