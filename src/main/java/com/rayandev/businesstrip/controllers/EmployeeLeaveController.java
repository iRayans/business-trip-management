package com.rayandev.businesstrip.controllers;

import com.rayandev.businesstrip.dtos.leaveDto.*;
import com.rayandev.businesstrip.services.EmployeeLeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employee-leaves")
@RequiredArgsConstructor
public class EmployeeLeaveController {

    private final EmployeeLeaveService employeeLeaveService;

    @PostMapping
    public ResponseEntity<EmployeeLeaveResponseDto> createLeave(
            @Valid @RequestBody CreateEmployeeLeaveRequestDto dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employeeLeaveService.createLeave(dto));
    }

    @GetMapping
    public ResponseEntity<Page<EmployeeLeaveResponseDto>> getLeaves(
            Pageable pageable) {

        return ResponseEntity.ok(employeeLeaveService.getLeaves(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeLeaveResponseDto> getLeave(
            @PathVariable UUID id) {

        return ResponseEntity.ok(employeeLeaveService.getLeave(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeLeaveResponseDto> updateLeave(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateEmployeeLeaveRequestDto dto) {

        return ResponseEntity.ok(employeeLeaveService.updateLeave(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLeave(@PathVariable UUID id) {

        employeeLeaveService.deleteLeave(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/overlaps")
    public ResponseEntity<List<EmployeeLeaveResponseDto>> checkOverlappingLeaves(
            @RequestParam UUID employeeId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate,
            @RequestParam(required = false) UUID excludeLeaveId) {

        return ResponseEntity.ok(
                employeeLeaveService.checkOverlappingLeaves(
                        employeeId, startDate, endDate, excludeLeaveId)
        );

    }

    @GetMapping("/overtime-conflicts")
    public List<LocalDate> checkOvertimeConflicts(
            @RequestParam UUID employeeId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {

        return employeeLeaveService.checkOvertimeConflicts(
                employeeId, startDate, endDate);
    }

    @GetMapping("/other-employees-on-leave")
    public OtherEmployeesOnLeaveResponseDto checkOtherEmployeesOnLeave(
            @RequestParam UUID employeeId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {

        return employeeLeaveService.checkOtherEmployeesOnLeave(
                employeeId, startDate, endDate);
    }

    @GetMapping("/statistics")
    public LeaveStatisticsResponseDto getLeaveStatistics() {
        return employeeLeaveService.getLeaveStatistics();
    }

    @GetMapping("/{employeeId}/leaves/summary")
    public ResponseEntity<EmployeeLeaveSummaryResponseDto> getEmployeeLeaveSummary(
            @PathVariable UUID employeeId,
            @RequestParam(required = false) Integer year) {

        return ResponseEntity.ok(employeeLeaveService.getEmployeeLeaveSummary(employeeId, year));
    }
}