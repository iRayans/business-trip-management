package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.leaveDto.*;
import com.rayandev.businesstrip.entites.Employee;
import com.rayandev.businesstrip.entites.EmployeeLeave;
import com.rayandev.businesstrip.entites.OvertimeEntry;
import com.rayandev.businesstrip.entites.enums.LeaveTypeEnum;
import com.rayandev.businesstrip.exceptions.BadRequestException;
import com.rayandev.businesstrip.exceptions.ResourceNotFoundException;
import com.rayandev.businesstrip.mappers.EmployeeLeaveMapper;
import com.rayandev.businesstrip.repositories.EmployeeLeaveRepository;
import com.rayandev.businesstrip.repositories.EmployeeRepository;
import com.rayandev.businesstrip.repositories.OvertimeRepository;
import com.rayandev.businesstrip.repositories.projections.EmployeeLeaveSummaryProjection;
import com.rayandev.businesstrip.services.EmployeeLeaveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static com.rayandev.businesstrip.constants.BusinessConstants.BUSINESS_ZONE;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeLeaveServiceImpl implements EmployeeLeaveService {

    private final EmployeeLeaveRepository employeeLeaveRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeLeaveMapper employeeLeaveMapper;
    private final OvertimeRepository overtimeRepository;

    @Override
    @Transactional
    public EmployeeLeaveResponseDto createLeave(CreateEmployeeLeaveRequestDto dto) {

        validateDates(dto.getStartDate(), dto.getEndDate());

        Employee employee = findEmployee(dto.getEmployeeId());

        EmployeeLeave leave = employeeLeaveMapper.toEntity(dto);
        leave.setEmployee(employee);

        EmployeeLeave savedLeave = employeeLeaveRepository.save(leave);
        log.info("Employee leave created: leaveId={}, employeeId={}", savedLeave.getId(), employee.getId());
        return employeeLeaveMapper.toDto(savedLeave);
    }

    @Override
    public EmployeeLeaveResponseDto getLeave(UUID id) {
        return employeeLeaveMapper.toDto(findLeave(id));
    }

    @Override
    public Page<EmployeeLeaveResponseDto> getLeaves(Pageable pageable) {
        return employeeLeaveRepository.findAll(pageable)
                .map(employeeLeaveMapper::toDto);
    }


    @Override
    @Transactional
    public EmployeeLeaveResponseDto updateLeave(
            UUID id, UpdateEmployeeLeaveRequestDto dto) {

        EmployeeLeave leave = findLeave(id);

        validateDates(dto.getStartDate(), dto.getEndDate());

        Employee employee = findEmployee(dto.getEmployeeId());

        employeeLeaveMapper.updateEntity(dto, leave);
        leave.setEmployee(employee);

        employeeLeaveRepository.flush();

        log.info("Employee leave updated: leaveId={}, employeeId={}", id, employee.getId());
        return employeeLeaveMapper.toDto(leave);
    }

    @Override
    @Transactional
    public void deleteLeave(UUID id) {
        EmployeeLeave leave = findLeave(id);
        employeeLeaveRepository.delete(leave);
        log.info("Employee leave deleted: leaveId={}", id);
    }

    @Transactional(readOnly = true)
    public List<EmployeeLeaveResponseDto> checkOverlappingLeaves(
            UUID employeeId,
            LocalDate startDate,
            LocalDate endDate,
            UUID excludeLeaveId) {

        validateDates(startDate, endDate);
        findEmployee(employeeId);

        return employeeLeaveRepository
                .findOverlappingLeaves(
                        employeeId, startDate, endDate, excludeLeaveId)
                .stream()
                .map(employeeLeaveMapper::toDto)
                .toList();
    }


    @Transactional(readOnly = true)
    public List<LocalDate> checkOvertimeConflicts(
            UUID employeeId,
            LocalDate startDate,
            LocalDate endDate) {

        validateDates(startDate, endDate);
        findEmployee(employeeId);

        return overtimeRepository.findConflictingOvertime(
                        employeeId,
                        startDate.withDayOfMonth(1),
                        endDate.withDayOfMonth(1))
                .stream()
                .map(OvertimeEntry::getOvertimeMonth)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OtherEmployeesOnLeaveResponseDto checkOtherEmployeesOnLeave(
            UUID employeeId,
            LocalDate startDate,
            LocalDate endDate) {

        validateDates(startDate, endDate);
        findEmployee(employeeId);

        List<EmployeeLeaveResponseDto> leaves = employeeLeaveRepository
                .findOtherEmployeesOnLeave(employeeId, startDate, endDate)
                .stream()
                .map(employeeLeaveMapper::toDto)
                .toList();

        long employeeCount = leaves.stream()
                .map(EmployeeLeaveResponseDto::getEmployeeId)
                .distinct()
                .count();

        return new OtherEmployeesOnLeaveResponseDto(employeeCount, leaves);
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveStatisticsResponseDto getLeaveStatistics() {

        LocalDate today = LocalDate.now(ZoneId.of("Asia/Riyadh"));

        LocalDate nextWeekStart = today.with(
                TemporalAdjusters.next(DayOfWeek.SUNDAY));

        LocalDate nextWeekEnd = nextWeekStart.plusDays(6);

        LocalDate nextMonthStart = today.with(
                TemporalAdjusters.firstDayOfNextMonth());

        LocalDate nextMonthEnd = nextMonthStart.with(
                TemporalAdjusters.lastDayOfMonth());

        return new LeaveStatisticsResponseDto(
                getLeavePeriod(today, today),
                getLeavePeriod(nextWeekStart, nextWeekEnd),
                getLeavePeriod(nextMonthStart, nextMonthEnd)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeLeaveSummaryResponseDto getEmployeeLeaveSummary(UUID employeeId, Integer year) {

        LocalDate today = LocalDate.now(BUSINESS_ZONE);
        int selectedYear = year != null ? year : today.getYear();

        if (selectedYear < 1 || selectedYear > 9999) {
            throw new BadRequestException("Year must be between 1 and 9999");
        }

        findEmployee(employeeId);

        LocalDate yearStart = LocalDate.of(selectedYear, 1, 1);
        LocalDate yearEnd = LocalDate.of(selectedYear, 12, 31);
        LocalDate cutoff = yearEnd.isBefore(today) ? yearEnd : today;

        List<EmployeeLeaveSummaryProjection> results =
                employeeLeaveRepository.getEmployeeLeaveSummary(employeeId, yearStart, cutoff);

        List<EmployeeLeaveTypeSummaryDto> breakdown = new ArrayList<>();

        long totalLeaves = 0;
        long totalLeaveDays = 0;
        boolean hasOverlappingLeaves = false;

        for (EmployeeLeaveSummaryProjection row : results) {

            if (row.getLeaveType() == null) {
                totalLeaves = row.getRecordCount();
                totalLeaveDays = row.getUniqueDays();
                hasOverlappingLeaves = row.getRecordedDays() > row.getUniqueDays();
                continue;
            }

            breakdown.add(new EmployeeLeaveTypeSummaryDto(
                    LeaveTypeEnum.valueOf(row.getLeaveType()),
                    row.getRecordCount(),
                    row.getRecordedDays()
            ));
        }

        return new EmployeeLeaveSummaryResponseDto(
                selectedYear,
                totalLeaves,
                totalLeaveDays,
                hasOverlappingLeaves,
                breakdown
        );
    }

    private EmployeeLeave findLeave(UUID id) {
        return employeeLeaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee " + id + " not found"));
    }

    private Employee findEmployee(UUID id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee " + id + " not found"));
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new BadRequestException("End date is before start date");
        }
    }

    private LeavePeriodResponseDto getLeavePeriod(
            LocalDate startDate, LocalDate endDate) {

        List<EmployeeLeaveResponseDto> leaves = employeeLeaveRepository
                .findLeavesByPeriod(startDate, endDate)
                .stream()
                .map(employeeLeaveMapper::toDto)
                .toList();

        long employeeCount = leaves.stream()
                .map(EmployeeLeaveResponseDto::getEmployeeId)
                .distinct()
                .count();

        return new LeavePeriodResponseDto(employeeCount, leaves);
    }
}
