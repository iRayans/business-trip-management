package com.rayandev.businesstrip.controllers;

import com.rayandev.businesstrip.dtos.TripAssignmentDto.CreateTripAssignmentRequestDto;
import com.rayandev.businesstrip.dtos.employeeDto.EmployeesAssignedToTripDto;
import com.rayandev.businesstrip.services.TripAssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/assignments")
@RequiredArgsConstructor
public class TripAssignmentController {

    private final TripAssignmentService tripAssignmentService;

    @PostMapping
    public ResponseEntity<Void> createAssignment(@Valid @RequestBody CreateTripAssignmentRequestDto requestDto) {
        tripAssignmentService.assignTrip(requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{tripId}/employees")
    public ResponseEntity<EmployeesAssignedToTripDto> getEmployeesByTripId(@PathVariable UUID tripId) {
        return ResponseEntity.ok(tripAssignmentService.findEmployeesByBusinessTripId(tripId));

    }

    @DeleteMapping("/{tripId}/employees/{employeeId}")
    public ResponseEntity<Void> removeEmployeeFromTrip(@PathVariable UUID tripId, @PathVariable UUID employeeId) {
        tripAssignmentService.removeEmployeeFromTrip(employeeId, tripId);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
