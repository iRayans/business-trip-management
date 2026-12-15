package com.rayandev.businesstrip.repositories.projections;

import java.util.UUID;

public interface EmployeeAllowanceOverviewProjection {

    UUID getEmployeeId();

    String getEmployeeNumber();

    String getFirstName();

    String getLastName();

    Boolean getIsActive();

    Long getConsumedDays();
}