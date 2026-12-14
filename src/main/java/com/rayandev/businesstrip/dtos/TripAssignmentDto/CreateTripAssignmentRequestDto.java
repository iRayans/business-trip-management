package com.rayandev.businesstrip.dtos.TripAssignmentDto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateTripAssignmentRequestDto {

    @NotEmpty(message = "At least one employee is required")
    private Set<@NotNull UUID> employeeIds;
    @NotNull
    UUID businessTripId;
}
