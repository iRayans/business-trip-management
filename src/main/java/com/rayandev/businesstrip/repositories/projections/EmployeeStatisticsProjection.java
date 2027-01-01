package com.rayandev.businesstrip.repositories.projections;

public interface EmployeeStatisticsProjection {

    Long getTotalEmployees();

    Long getActiveEmployees();

    Long getInactiveEmployees();

    Long getAvailableEmployees();

    Long getEmployeesOnLeave();

    Long getEmployeesOnTrip();
}