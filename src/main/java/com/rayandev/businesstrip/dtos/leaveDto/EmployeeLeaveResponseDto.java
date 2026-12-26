package com.rayandev.businesstrip.dtos.leaveDto;

import com.rayandev.businesstrip.entites.enums.LeaveTypeEnum;
import com.rayandev.businesstrip.entites.enums.LocationTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeLeaveResponseDto {

    private UUID id;
    private UUID employeeId;
    private String employeeNumber;
    private String firstName;
    private String lastName;
    private LeaveTypeEnum leaveType;
    private LocationTypeEnum locationType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Instant createdAt;
    private Instant updatedAt;
}