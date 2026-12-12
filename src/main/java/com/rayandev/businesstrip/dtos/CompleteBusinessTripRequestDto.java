package com.rayandev.businesstrip.dtos;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompleteBusinessTripRequestDto {
    @NotNull(message = "Actual end date is required")
    @PastOrPresent(message = "Actual end date cannot be in the future")
    private LocalDate actualEndDate;
}
