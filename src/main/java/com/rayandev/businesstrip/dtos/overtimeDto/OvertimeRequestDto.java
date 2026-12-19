package com.rayandev.businesstrip.dtos.overtimeDto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.UUID;

@Data
public class OvertimeRequestDto {
    @NotNull
    private UUID employeeId;

    @NotNull @Min(1) @Max(9999)
    private Integer year;

    @NotNull @Min(1) @Max(12)
    private Integer month;
}
