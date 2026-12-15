package com.rayandev.businesstrip.services;

import com.rayandev.businesstrip.dtos.dashboardDto.DashboardSummaryResponseDto;

public interface DashboardService {
    DashboardSummaryResponseDto getDashboardSummary(Integer year);

}
