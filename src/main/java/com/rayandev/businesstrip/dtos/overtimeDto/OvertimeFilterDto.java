package com.rayandev.businesstrip.dtos.overtimeDto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class OvertimeFilterDto {
    private String search = "";

    @Min(1) @Max(9999)
    private Integer year;

    @Min(1) @Max(12)
    private Integer month;
}
