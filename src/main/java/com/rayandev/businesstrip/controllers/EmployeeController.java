package com.rayandev.businesstrip.controllers;

import com.rayandev.businesstrip.dtos.dashboardDto.EmployeeAllowanceOverviewResponseDto;
import com.rayandev.businesstrip.dtos.employeeDto.*;
import com.rayandev.businesstrip.dtos.employeeDto.reports.EmployeeTripReportRequestDto;
import com.rayandev.businesstrip.services.EmployeeService;
import com.rayandev.businesstrip.services.EmployeeTripPdfExportService;
import com.rayandev.businesstrip.services.impls.EmployeeAllowanceExportService;
import com.rayandev.businesstrip.services.impls.EmployeeAllowanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.Year;
import java.util.UUID;

import static com.rayandev.businesstrip.constants.BusinessConstants.BUSINESS_ZONE;

@RestController
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final EmployeeAllowanceService employeeAllowanceService;
    private final EmployeeAllowanceExportService employeeAllowanceExportService;
    private final EmployeeTripPdfExportService employeeTripPdfExportService;

    @PostMapping
    public ResponseEntity<EmployeeResponseDto> createEmployee(@Valid @RequestBody CreateEmployeeRequestDto createEmployeeRequestDto) {
        EmployeeResponseDto employee = employeeService.createEmployee(createEmployeeRequestDto);

        return new ResponseEntity<>(employee, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<EmployeeResponseDto>> getEmployees(Pageable pageable, @RequestParam(required = false) String search) {
        return ResponseEntity.ok(employeeService.getEmployees(search, pageable));
    }

    @GetMapping("/{empId}")
    public ResponseEntity<EmployeeResponseDto> getEmployee(@PathVariable UUID empId) {
        return ResponseEntity.ok(employeeService.getEmployee(empId));
    }

    @PutMapping("/{empId}")
    public ResponseEntity<EmployeeResponseDto> updateEmployee(@Valid @RequestBody UpdateEmployeeRequestDto requestDto, @PathVariable UUID empId) {
        return ResponseEntity.ok(employeeService.updateEmployee(empId, requestDto));
    }


    @GetMapping("/{employeeId}/allowance")
    public ResponseEntity<EmployeeAllowanceResponseDto> getEmployeeAllwoance(@PathVariable UUID employeeId, @RequestParam(required = false) Integer year) {
        if (year == null) {
            return ResponseEntity.ok(
                    employeeAllowanceService.getAnnualAllowance(employeeId)
            );
        }

        return ResponseEntity.ok(
                employeeAllowanceService.getAnnualAllowance(employeeId, year)
        );
    }

    @GetMapping("/{employeeId}/trips")
    public ResponseEntity<EmployeeTripHistoryResponseDto> getEmployeeTripHistory(
            @PathVariable UUID employeeId,
            Pageable pageable) {

        return ResponseEntity.ok(
                employeeAllowanceService.getEmployeeAllowanceHistory(
                        employeeId, pageable)
        );
    }

    @GetMapping("/allowances")
    public ResponseEntity<Page<EmployeeAllowanceOverviewResponseDto>> getEmployeesAllowanceOverview(
            @RequestParam(required = false) Integer year,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                employeeAllowanceService.getEmployeesAllowanceOverview(
                        year, pageable
                )
        );
    }

    @GetMapping("/allowances/export")
    public ResponseEntity<byte[]> exportAnnualAllowance(
            @RequestParam(required = false) Integer year) {

        int selectedYear = year != null
                ? year
                : Year.now(BUSINESS_ZONE).getValue();

        byte[] file = employeeAllowanceExportService
                .exportAnnualAllowance(selectedYear);

        String filename = "annual-allowance-" + selectedYear + ".xlsx";

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .body(file);
    }

    @PostMapping("/trips/export/pdf")
    public ResponseEntity<byte[]> exportEmployeeTrips(@Valid @RequestBody EmployeeTripReportRequestDto request) {
        byte[] pdf = employeeTripPdfExportService.export(request);
        LocalDate todayDate = LocalDate.now();
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("employee-trips-" + todayDate + ".pdf").build().toString())
                .body(pdf);
    }
}
