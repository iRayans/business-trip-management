package com.rayandev.businesstrip.dtos.leaveDto;

import java.util.List;

public record EmployeeLeaveSummaryResponseDto(
        int year,
        long totalLeaves,
        long totalLeaveDays,
        boolean hasOverlappingLeaves,
        List<EmployeeLeaveTypeSummaryDto> breakdown
) {
}