package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.EmployeeAllowanceResponseDto;
import com.rayandev.businesstrip.entites.Employee;
import com.rayandev.businesstrip.excpetions.EmployeeNotFoundException;
import com.rayandev.businesstrip.repositories.EmployeeRepository;
import com.rayandev.businesstrip.repositories.TripAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Year;
import java.time.ZoneId;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeAllowanceService {

    private final TripAssignmentRepository tripAssignmentRepository;
    private final EmployeeRepository employeeRepository;


    private static final int ANNUAL_ALLOWANCE = 60;


    public EmployeeAllowanceResponseDto getAnnualAllowance(UUID employeeId, int year) {
        Employee employee = findEmployeeById(employeeId);

        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);
        Long consumedDays = tripAssignmentRepository.calculateConsumedDays(employeeId, startDate, endDate);
        Long remainingDays = ANNUAL_ALLOWANCE - consumedDays;

        EmployeeAllowanceResponseDto responseDto = new EmployeeAllowanceResponseDto(
                employee.getId(),
                year,
                ANNUAL_ALLOWANCE,
                consumedDays,
                remainingDays
        );

        return responseDto;
    }


    public EmployeeAllowanceResponseDto getAnnualAllowance(UUID employeeId) {
        int year = Year.now(ZoneId.of("Asia/Riyadh")).getValue();
        return getAnnualAllowance(employeeId, year);
    }

    private Employee findEmployeeById(UUID id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee with id:" + id + " not found"));
        return employee;
    }
}
