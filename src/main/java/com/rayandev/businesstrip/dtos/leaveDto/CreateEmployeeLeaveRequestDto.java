package com.rayandev.businesstrip.dtos.leaveDto;

import com.rayandev.businesstrip.entites.enums.LeaveTypeEnum;
import com.rayandev.businesstrip.entites.enums.LocationTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateEmployeeLeaveRequestDto {

    @NotNull
    private UUID employeeId;

    @NotNull
    private LeaveTypeEnum leaveType;

    @NotNull
    private LocationTypeEnum locationType;

    @NotNull
    private LocalDate startDate;

    @NotNull
    private LocalDate endDate;
}