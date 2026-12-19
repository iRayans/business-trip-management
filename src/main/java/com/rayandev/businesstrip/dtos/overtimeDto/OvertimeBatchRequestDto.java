package com.rayandev.businesstrip.dtos.overtimeDto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;
import java.util.UUID;

@Data
public class OvertimeBatchRequestDto {
    @NotNull
    private UUID employeeId;

    @NotNull @Min(1) @Max(9999)
    private Integer year;

    @NotEmpty @Size(max = 12)
    private List<@NotNull @Min(1) @Max(12) Integer> months;
}
