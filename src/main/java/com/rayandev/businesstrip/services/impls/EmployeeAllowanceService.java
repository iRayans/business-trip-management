package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.dashboardDto.EmployeeAllowanceOverviewResponseDto;
import com.rayandev.businesstrip.dtos.employeeDto.EmployeeAllowanceResponseDto;
import com.rayandev.businesstrip.dtos.employeeDto.EmployeeTripHistoryResponseDto;
import com.rayandev.businesstrip.entites.BusinessTrip;
import com.rayandev.businesstrip.entites.Employee;
import com.rayandev.businesstrip.excpetions.EmployeeNotFoundException;
import com.rayandev.businesstrip.mappers.BusinessTripMapper;
import com.rayandev.businesstrip.repositories.EmployeeRepository;
import com.rayandev.businesstrip.repositories.TripAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.Year;
import java.util.UUID;

import static com.rayandev.businesstrip.constants.BusinessConstants.ANNUAL_ALLOWANCE;
import static com.rayandev.businesstrip.constants.BusinessConstants.BUSINESS_ZONE;

@Service
@RequiredArgsConstructor
public class EmployeeAllowanceService {

    private final TripAssignmentRepository tripAssignmentRepository;
    private final EmployeeRepository employeeRepository;
    private final BusinessTripMapper businessTripMapper;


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
        int year = Year.now(BUSINESS_ZONE).getValue();
        return getAnnualAllowance(employeeId, year);
    }

    public EmployeeTripHistoryResponseDto getEmployeeAllowanceHistory(UUID employeeId, Pageable pageable) {

        Employee employee = findEmployeeById(employeeId);

        Page<BusinessTrip> businessTrips =
                tripAssignmentRepository.findBusinessTripsByEmployeeId(
                        employeeId, pageable);

        return new EmployeeTripHistoryResponseDto(
                employee.getId(),
                businessTrips.map(businessTripMapper::toDto)
        );
    }

    @Transactional(readOnly = true)
    public Page<EmployeeAllowanceOverviewResponseDto> getEmployeesAllowanceOverview(
            Integer year,
            Pageable pageable
    ) {
        int selectedYear = year != null
                ? year
                : Year.now(BUSINESS_ZONE).getValue();

        if (selectedYear < 1 || selectedYear > 9999) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Year must be between 1 and 9999"
            );
        }

        LocalDate yearStart = LocalDate.of(selectedYear, 1, 1);
        LocalDate yearEnd = LocalDate.of(selectedYear, 12, 31);

        return employeeRepository
                .getEmployeesAllowanceOverview(
                        yearStart, yearEnd, pageable
                )
                .map(projection -> new EmployeeAllowanceOverviewResponseDto(
                        projection.getEmployeeId(),
                        projection.getEmployeeNumber(),
                        projection.getFirstName(),
                        projection.getLastName(),
                        projection.getIsActive(),
                        selectedYear,
                        ANNUAL_ALLOWANCE,
                        projection.getConsumedDays(),
                        ANNUAL_ALLOWANCE - projection.getConsumedDays()
                ));
    }

    private Employee findEmployeeById(UUID id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee with id:" + id + " not found"));
        return employee;
    }
}
