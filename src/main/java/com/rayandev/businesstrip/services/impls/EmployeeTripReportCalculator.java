package com.rayandev.businesstrip.services.impls;


import com.rayandev.businesstrip.dtos.employeeDto.reports.EmployeeTripReportDto;
import com.rayandev.businesstrip.dtos.employeeDto.reports.TripReportDetailDto;
import com.rayandev.businesstrip.entites.enums.BusinessTripTypeEnum;
import com.rayandev.businesstrip.repositories.projections.EmployeeTripReportProjection;

import java.time.LocalDate;
import java.time.Year;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static com.rayandev.businesstrip.constants.BusinessConstants.ANNUAL_ALLOWANCE;
import static com.rayandev.businesstrip.constants.BusinessConstants.BUSINESS_ZONE;

final class EmployeeTripReportCalculator {
    private EmployeeTripReportCalculator() {
    }

    static EmployeeTripReportDto calculate(List<EmployeeTripReportProjection> rows,
                                           Integer year, BusinessTripTypeEnum type) {
        var employee = rows.getFirst();
        var trips = new ArrayList<TripReportDetailDto>();
        var usage = new TreeMap<Integer, Long>(Comparator.reverseOrder());
        usage.put(year == null ? Year.now(BUSINESS_ZONE).getValue() : year, 0L);
        long total = 0;

        for (var row : rows) {
            if (row.getDecisionNumber() == null) continue;
            LocalDate from = row.getActualStartDate();
            LocalDate to = row.getActualEndDate();
            if (year != null) {
                from = later(from, LocalDate.of(year, 1, 1));
                to = earlier(to, LocalDate.of(year, 12, 31));
                if (from.isAfter(to)) continue;
            }

            // Both types consume the same annual allowance.
            for (int y = from.getYear(); y <= to.getYear(); y++) {
                LocalDate start = later(from, LocalDate.of(y, 1, 1));
                LocalDate end = earlier(to, LocalDate.of(y, 12, 31));
                usage.merge(y, days(start, end), Long::sum);
            }

            var actualType = BusinessTripTypeEnum.valueOf(row.getTripType());
            if (type != null && type != actualType) continue;
            long count = days(from, to);
            total += count;
            trips.add(new TripReportDetailDto(row.getDecisionNumber(), row.getTripName(),
                    row.getDestination(), actualType, from, to, count));
        }

        var remaining = new HashMap<Integer, Long>();
        usage.forEach((y, used) -> remaining.put(y, ANNUAL_ALLOWANCE - used));
        return new EmployeeTripReportDto(employee.getEmployeeNumber(),
                employee.getFirstName() + " " + employee.getLastName(),
                List.copyOf(trips), total, Collections.unmodifiableMap(usage), Map.copyOf(remaining));
    }

    private static LocalDate later(LocalDate a, LocalDate b) {
        return a.isAfter(b) ? a : b;
    }

    private static LocalDate earlier(LocalDate a, LocalDate b) {
        return a.isBefore(b) ? a : b;
    }

    private static long days(LocalDate start, LocalDate end) {
        return ChronoUnit.DAYS.between(start, end) + 1;
    }
}
