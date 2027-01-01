package com.rayandev.businesstrip.repositories.projections;

public interface EmployeeLeaveSummaryProjection {

    String getLeaveType();

    Long getRecordCount();

    Long getRecordedDays();

    Long getUniqueDays();
}