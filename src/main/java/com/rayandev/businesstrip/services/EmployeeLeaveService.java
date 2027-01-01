package com.rayandev.businesstrip.services;

import com.rayandev.businesstrip.dtos.leaveDto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface EmployeeLeaveService {

    EmployeeLeaveResponseDto createLeave(CreateEmployeeLeaveRequestDto dto);

    EmployeeLeaveResponseDto getLeave(UUID id);

    Page<EmployeeLeaveResponseDto> getLeaves(Pageable pageable);

    EmployeeLeaveResponseDto updateLeave(UUID id, UpdateEmployeeLeaveRequestDto dto);

    void deleteLeave(UUID id);

    List<EmployeeLeaveResponseDto> checkOverlappingLeaves(UUID employeeId, LocalDate startDate, LocalDate endDate, UUID excludeLeaveId);

    List<LocalDate> checkOvertimeConflicts(UUID employeeId, LocalDate startDate, LocalDate endDate);

    OtherEmployeesOnLeaveResponseDto checkOtherEmployeesOnLeave(UUID employeeId, LocalDate startDate, LocalDate endDate);

    LeaveStatisticsResponseDto getLeaveStatistics();

    EmployeeLeaveSummaryResponseDto getEmployeeLeaveSummary(UUID employeeId, Integer year);
}
