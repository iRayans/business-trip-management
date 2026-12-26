package com.rayandev.businesstrip.dtos.leaveDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LeaveStatisticsResponseDto {

    private LeavePeriodResponseDto currentlyOnLeave;
    private LeavePeriodResponseDto nextWeek;
    private LeavePeriodResponseDto nextMonth;
}