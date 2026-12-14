package com.rayandev.businesstrip.dtos.employeeDto;

import com.rayandev.businesstrip.dtos.businessTripDto.BusinessTripResponseDto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeTripHistoryResponseDto {
    private UUID employeeId;
    Page<BusinessTripResponseDto> businessTripDto;
}
