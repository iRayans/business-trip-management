package com.rayandev.businesstrip.dtos.leaveDto;

import com.rayandev.businesstrip.entites.enums.LeaveTypeEnum;

public record EmployeeLeaveTypeSummaryDto(
        LeaveTypeEnum leaveType,
        long leaveCount,
        long recordedDays
) {
}