package com.rayandev.businesstrip.dtos.businessTripDto;

import com.rayandev.businesstrip.entites.enums.BusinessTripStatusEnum;
import com.rayandev.businesstrip.entites.enums.BusinessTripTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BusinessTripResponseDto {
    private UUID id;
    private String name;
    private String destination;
    private BusinessTripTypeEnum type;
    private BusinessTripStatusEnum status;
    private String purpose;
    private String decisionNumber;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate actualStartDate;
    private LocalDate actualEndDate;
    private Instant createdAt;
    private Instant updatedAt;
}
