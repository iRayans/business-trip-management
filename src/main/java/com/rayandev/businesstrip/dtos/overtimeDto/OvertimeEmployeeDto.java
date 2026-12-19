package com.rayandev.businesstrip.dtos.overtimeDto;

import lombok.Data;
import java.util.UUID;

@Data
public class OvertimeEmployeeDto {
    private UUID employeeId;
    private String employeeNumber;
    private String employeeName;
}
