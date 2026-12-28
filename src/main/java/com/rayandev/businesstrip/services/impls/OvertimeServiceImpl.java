package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.overtimeDto.*;
import com.rayandev.businesstrip.entites.Employee;
import com.rayandev.businesstrip.entites.OvertimeEntry;
import com.rayandev.businesstrip.entites.enums.EmployeeTypeEnum;
import com.rayandev.businesstrip.excpetions.EmployeeNotFoundException;
import com.rayandev.businesstrip.excpetions.OvertimeEligibilityException;
import com.rayandev.businesstrip.excpetions.OvertimeNotFoundException;
import com.rayandev.businesstrip.mappers.OvertimeMapper;
import com.rayandev.businesstrip.repositories.EmployeeRepository;
import com.rayandev.businesstrip.repositories.OvertimeRepository;
import com.rayandev.businesstrip.services.OvertimeService;
import com.rayandev.businesstrip.services.OvertimeQuotaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;
import java.util.List;
import java.util.TreeSet;
import com.rayandev.businesstrip.excpetions.OvertimeConflictException;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OvertimeServiceImpl implements OvertimeService {
    private final OvertimeRepository overtimeRepository;
    private final EmployeeRepository employeeRepository;
    private final OvertimeMapper mapper;
    private final OvertimeQuotaService overtimeQuotaService;

    @Override
    public Page<OvertimeEmployeeDto> candidates(String search, Pageable pageable) {
        return employeeRepository.findOvertimeCandidates(EmployeeTypeEnum.CIVILIAN, search.strip(), pageable)
                .map(mapper::toEmployeeDto);
    }

    @Override
    public Page<OvertimeResponseDto> search(OvertimeFilterDto filter, Pageable pageable) {
        Integer year = filter.getYear();
        int month = filter.getMonth() == null ? 0 : filter.getMonth();
        LocalDate start = LocalDate.of(year == null ? 1 : year, 1, 1);
        LocalDate end = LocalDate.of(year == null ? 9999 : year, 12, 31);
        String term = filter.getSearch() == null ? "" : filter.getSearch().strip();
        return overtimeRepository.search(term, start, end, month, pageable).map(mapper::toDto);
    }

    @Override
    public OvertimeResponseDto get(UUID id) {
        return mapper.toDto(requireEntry(id));
    }

    @Override
    @Transactional
    public OvertimeResponseDto create(OvertimeRequestDto request) {
        OvertimeResponseDto response = save(new OvertimeEntry(), request);
        log.info("Overtime entry created: overtimeId={}, employeeId={}", response.getId(), request.getEmployeeId());
        return response;
    }

    @Override
    @Transactional
    public OvertimeResponseDto update(UUID id, OvertimeRequestDto request) {
        OvertimeResponseDto response = save(requireEntry(id), request);
        log.info("Overtime entry updated: overtimeId={}, employeeId={}", id, request.getEmployeeId());
        return response;
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        overtimeRepository.delete(requireEntry(id));
        log.info("Overtime entry deleted: overtimeId={}", id);
    }

    private OvertimeEntry requireEntry(UUID id) {
        return overtimeRepository.findById(id).orElseThrow(() ->
                new OvertimeNotFoundException("Overtime entry not found: " + id));
    }

    @Override
    @Transactional
    public List<OvertimeResponseDto> createBatch(OvertimeBatchRequestDto request) {
        Employee employee = requireCivilian(request.getEmployeeId());
        List<LocalDate> dates = request.getMonths().stream()
                .map(month -> LocalDate.of(request.getYear(), month, 1)).sorted().toList();
        checkAvailable(employee.getId(), dates, null);
        overtimeQuotaService.validateSeatAvailability(dates, null);
        List<OvertimeEntry> entries = dates.stream().map(date -> {
            OvertimeEntry entry = new OvertimeEntry();
            entry.setEmployee(employee);
            entry.setOvertimeMonth(date);
            return entry;
        }).toList();
        List<OvertimeResponseDto> responses = overtimeRepository.saveAll(entries).stream().map(mapper::toDto).toList();
        log.info("Overtime entries created: employeeId={}, count={}", employee.getId(), responses.size());
        return responses;
    }

    private OvertimeResponseDto save(OvertimeEntry entry, OvertimeRequestDto request) {
        Employee employee = requireCivilian(request.getEmployeeId());
        LocalDate date = LocalDate.of(request.getYear(), request.getMonth(), 1);
        checkAvailable(employee.getId(), List.of(date), entry.getId());
        overtimeQuotaService.validateSeatAvailability(List.of(date), entry.getOvertimeMonth());
        entry.setEmployee(employee);
        entry.setOvertimeMonth(date);
        return mapper.toDto(overtimeRepository.save(entry));
    }

    private Employee requireCivilian(UUID id) {
        // Serialize all application writes targeting this employee until commit.
        Employee employee = employeeRepository.findForOvertime(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found: " + id));
        if (employee.getEmployeeType() != EmployeeTypeEnum.CIVILIAN) {
            throw new OvertimeEligibilityException("Only civilian employees are eligible for overtime.");
        }
        return employee;
    }

    private void checkAvailable(UUID id, List<LocalDate> dates, UUID editingId) {
        var conflicts = new TreeSet<Integer>();
        var seen = new TreeSet<LocalDate>();
        for (LocalDate date : dates) {
            if (!seen.add(date)) conflicts.add(date.getMonthValue());
        }
        for (var existing : overtimeRepository.findByEmployee_IdAndOvertimeMonthIn(id, dates)) {
            if (!existing.getId().equals(editingId)) {
                conflicts.add(existing.getOvertimeMonth().getMonthValue());
            }
        }
        if (!conflicts.isEmpty()) throw new OvertimeConflictException(List.copyOf(conflicts));
    }
}
