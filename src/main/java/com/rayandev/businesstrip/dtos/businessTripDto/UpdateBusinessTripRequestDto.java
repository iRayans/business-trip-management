package com.rayandev.businesstrip.dtos.businessTripDto;

import com.rayandev.businesstrip.entites.enums.BusinessTripTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateBusinessTripRequestDto {

    @NotBlank(message = "Name is required")
    @Size(max = 50)
    private String name;

    @NotBlank(message = "Destination is required")
    @Size(max = 255)
    private String destination;

    @NotBlank(message = "Decision number is required")
    @Size(max = 50, message = "Decision number must not exceed 50 characters")
    @Pattern(regexp = "^[0-9]+$", message = "Decision number must contain digits only")
    private String decisionNumber;
    
    @NotNull(message = "Type is required")
    private BusinessTripTypeEnum type;

    private String purpose;


    private LocalDate startDate;

    private LocalDate endDate;

    private LocalDate actualStartDate;

    private LocalDate actualEndDate;
}