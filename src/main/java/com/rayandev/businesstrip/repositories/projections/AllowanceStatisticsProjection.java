package com.rayandev.businesstrip.repositories.projections;

public interface AllowanceStatisticsProjection {

    Long getExhaustedAllowance();

    Long getExceededAllowance();
}