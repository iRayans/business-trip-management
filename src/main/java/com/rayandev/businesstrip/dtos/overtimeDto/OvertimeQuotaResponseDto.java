package com.rayandev.businesstrip.dtos.overtimeDto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class OvertimeQuotaResponseDto {

    private Integer year;
    private boolean configured;
    private Integer totalSeats;
    private Integer unallocatedSeats;
    private Integer usedSeats;
    private List<MonthlyOvertimeQuotaResponseDto> months;
}