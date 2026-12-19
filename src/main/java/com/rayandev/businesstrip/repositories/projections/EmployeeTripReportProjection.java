package com.rayandev.businesstrip.repositories.projections;

import java.time.LocalDate;
import java.util.UUID;

public interface EmployeeTripReportProjection {
    UUID getEmployeeId();

    String getEmployeeNumber();

    String getFirstName();

    String getLastName();

    String getDecisionNumber();

    String getTripName();

    String getDestination();

    String getTripType();

    LocalDate getActualStartDate();

    LocalDate getActualEndDate();
}
