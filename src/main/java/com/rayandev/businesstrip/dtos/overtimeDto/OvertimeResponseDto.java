package com.rayandev.businesstrip.dtos.overtimeDto;

import lombok.Data;
import java.util.UUID;

@Data
public class OvertimeResponseDto {
    private UUID employeeId;
    private String employeeNumber;
    private String employeeName;
    private UUID id;
    private int year;
    private int month;
}
