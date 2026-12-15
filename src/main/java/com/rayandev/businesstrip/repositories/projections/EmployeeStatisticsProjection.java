package com.rayandev.businesstrip.repositories.projections;

public interface EmployeeStatisticsProjection {
    Long getTotalEmployees();

    Long getActiveEmployees();

    Long getInactiveEmployees();

}