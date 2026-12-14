package com.rayandev.businesstrip.dtos.businessTripDto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StartBusinessTripRequestDto {
    @NotNull(message = "Actual start date is required")
    @PastOrPresent(message = "Actual start date cannot be in the future")
    private LocalDate actualStartDate;
}
