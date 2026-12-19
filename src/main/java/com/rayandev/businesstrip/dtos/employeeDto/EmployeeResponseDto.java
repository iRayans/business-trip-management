package com.rayandev.businesstrip.dtos.employeeDto;

import com.rayandev.businesstrip.entites.enums.EmployeeTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeResponseDto {
    private UUID id;
    private String employeeNumber;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private boolean isActive;
    private EmployeeTypeEnum employeeType;
    private Instant createdAt;
    private Instant updatedAt;
}
