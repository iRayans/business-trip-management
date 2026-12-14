package com.rayandev.businesstrip.services;

import com.rayandev.businesstrip.dtos.TripAssignmentDto.CreateTripAssignmentRequestDto;
import com.rayandev.businesstrip.dtos.employeeDto.EmployeesAssignedToTripDto;

import java.util.UUID;

public interface TripAssignmentService {
    void assignTrip(CreateTripAssignmentRequestDto requestDto);

    EmployeesAssignedToTripDto findEmployeesByBusinessTripId(UUID businessTripId);

    void removeEmployeeFromTrip(UUID employeeId, UUID businessTripId);


}
