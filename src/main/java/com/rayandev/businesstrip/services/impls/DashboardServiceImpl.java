package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.dashboardDto.DashboardSummaryResponseDto;
import com.rayandev.businesstrip.repositories.BusinessTripRepository;
import com.rayandev.businesstrip.repositories.EmployeeRepository;
import com.rayandev.businesstrip.repositories.TripAssignmentRepository;
import com.rayandev.businesstrip.repositories.projections.AllowanceStatisticsProjection;
import com.rayandev.businesstrip.repositories.projections.EmployeeStatisticsProjection;
import com.rayandev.businesstrip.repositories.projections.TripStatisticsProjection;
import com.rayandev.businesstrip.services.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Year;

import static com.rayandev.businesstrip.constants.BusinessConstants.ANNUAL_ALLOWANCE;
import static com.rayandev.businesstrip.constants.BusinessConstants.BUSINESS_ZONE;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final EmployeeRepository employeeRepository;
    private final BusinessTripRepository businessTripRepository;
    private final TripAssignmentRepository tripAssignmentRepository;

    @Override
    // Optimize read operations by avoiding unnecessary dirty checking and automatic flushing.
    @Transactional(readOnly = true)
    public DashboardSummaryResponseDto getDashboardSummary(Integer year) {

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

        Instant yearStartInstant = yearStart
                .atStartOfDay(BUSINESS_ZONE)
                .toInstant();

        Instant nextYearStartInstant = yearStart
                .plusYears(1)
                .atStartOfDay(BUSINESS_ZONE)
                .toInstant();

        EmployeeStatisticsProjection employeeStats =
                employeeRepository.getEmployeeStatistics();

        TripStatisticsProjection tripStats =
                businessTripRepository.getTripStatistics(
                        yearStartInstant,
                        nextYearStartInstant
                );

        AllowanceStatisticsProjection allowanceStats =
                tripAssignmentRepository.getAllowanceStatistics(
                        yearStart,
                        yearEnd,
                        ANNUAL_ALLOWANCE
                );

        return new DashboardSummaryResponseDto(
                selectedYear,
                employeeStats.getTotalEmployees(),
                employeeStats.getActiveEmployees(),
                employeeStats.getInactiveEmployees(),
                tripStats.getScheduledTrips(),
                tripStats.getOngoingTrips(),
                tripStats.getCompletedTrips(),
                allowanceStats.getExhaustedAllowance(),
                allowanceStats.getExceededAllowance()
        );
    }
}