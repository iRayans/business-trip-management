package com.rayandev.businesstrip.dtos.overtimeDto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MonthlyOvertimeQuotaResponseDto {

    private Integer month;
    private Integer allocatedSeats;
    private Integer usedSeats;
    private Integer remainingSeats;
}