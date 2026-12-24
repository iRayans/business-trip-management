package com.rayandev.businesstrip.dtos.overtimeDto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;

@Data
public class CreateOvertimeQuotaRequestDto {

    @NotNull
    @Min(1)
    @Max(9999)
    private Integer year;

    @NotNull
    @PositiveOrZero
    private Integer totalSeats;

    @NotNull
    @Size(min = 12, max = 12)
    private List<@NotNull @PositiveOrZero Integer> allocations;
}