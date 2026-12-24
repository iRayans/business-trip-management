package com.rayandev.businesstrip.repositories.projections;

import java.time.LocalDate;

public interface MonthlyOvertimeUsageProjection {

    LocalDate getOvertimeMonth();

    Long getUsedSeats();
}