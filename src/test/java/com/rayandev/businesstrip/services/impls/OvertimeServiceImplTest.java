package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.overtimeDto.*;
import com.rayandev.businesstrip.entites.Employee;
import com.rayandev.businesstrip.entites.OvertimeEntry;
import com.rayandev.businesstrip.entites.enums.EmployeeTypeEnum;
import com.rayandev.businesstrip.excpetions.*;
import com.rayandev.businesstrip.mappers.OvertimeMapper;
import com.rayandev.businesstrip.repositories.EmployeeRepository;
import com.rayandev.businesstrip.repositories.OvertimeRepository;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OvertimeServiceImplTest {
    private final EmployeeRepository employees = mock(EmployeeRepository.class);
    private final OvertimeRepository entries = mock(OvertimeRepository.class);
    private final OvertimeServiceImpl service = new OvertimeServiceImpl(entries, employees,
            Mappers.getMapper(OvertimeMapper.class));
    private final Employee employee = new Employee();
    private final OvertimeRequestDto request = new OvertimeRequestDto();

    OvertimeServiceImplTest() {
        employee.setId(UUID.randomUUID());
        employee.setFirstName("Rayan");
        employee.setLastName("Salah");
        employee.setEmployeeType(EmployeeTypeEnum.CIVILIAN);
        request.setEmployeeId(employee.getId());
        request.setYear(2026);
        request.setMonth(6);
        when(employees.findForOvertime(employee.getId())).thenReturn(Optional.of(employee));
        when(entries.save(any(OvertimeEntry.class))).thenAnswer(call -> {
            OvertimeEntry entry = call.getArgument(0);
            if (entry.getId() == null) entry.setId(UUID.randomUUID());
            return entry;
        });
    }

    @Test
    void createsThreeDistinctMonths() {
        when(entries.saveAll(anyList())).thenAnswer(call -> call.getArgument(0));
        var saved = service.createBatch(batch(12, 6, 9));
        assertEquals(List.of(6, 9, 12), saved.stream().map(OvertimeResponseDto::getMonth).toList());
        assertEquals("Rayan Salah", saved.getFirst().getEmployeeName());
    }

    private OvertimeBatchRequestDto batch(Integer... values) {
        var dto = new OvertimeBatchRequestDto();
        dto.setEmployeeId(employee.getId());
        dto.setYear(2026);
        dto.setMonths(List.of(values));
        return dto;
    }

    @Test
    void repeatedPayloadMonthIsRejected() {
        assertThrows(OvertimeConflictException.class, () -> service.createBatch(batch(1, 1)));
        verify(entries, never()).saveAll(anyList());
    }

    @Test
    void existingMonthBlocksEntireBatchAndSingleCreateAndConflictingEdit() {
        var june = new OvertimeEntry();
        june.setId(UUID.randomUUID());
        june.setOvertimeMonth(LocalDate.of(2026, 6, 1));
        when(entries.findByEmployee_IdAndOvertimeMonthIn(eq(employee.getId()), anyList()))
                .thenReturn(List.of(june));
        var conflict = assertThrows(OvertimeConflictException.class,
                () -> service.createBatch(batch(1, 6, 12)));
        assertEquals(List.of(6), conflict.getMonths());
        assertThrows(OvertimeConflictException.class, () -> service.create(request));
        var other = new OvertimeEntry();
        other.setId(UUID.randomUUID());
        when(entries.findById(other.getId())).thenReturn(Optional.of(other));
        assertThrows(OvertimeConflictException.class, () -> service.update(other.getId(), request));
        verify(entries, never()).saveAll(anyList());
        verify(entries, never()).save(any(OvertimeEntry.class));
        when(entries.findById(june.getId())).thenReturn(Optional.of(june));
        assertEquals(june.getId(), service.update(june.getId(), request).getId());
    }

    @Test
    void militaryEmployeeCannotBeSelectedOnCreateOrUpdate() {
        employee.setEmployeeType(EmployeeTypeEnum.MILITARY);
        assertThrows(OvertimeEligibilityException.class, () -> service.createBatch(batch(6)));
        UUID id = UUID.randomUUID();
        when(entries.findById(id)).thenReturn(Optional.of(new OvertimeEntry()));
        assertThrows(OvertimeEligibilityException.class, () -> service.create(request));
        assertThrows(OvertimeEligibilityException.class, () -> service.update(id, request));
        verify(entries, never()).save(any(OvertimeEntry.class));
    }

    @Test
    void unknownEmployeeIsRejected() {
        request.setEmployeeId(UUID.randomUUID());
        assertThrows(EmployeeNotFoundException.class, () -> service.create(request));
    }

    @Test
    void editAndDeleteTargetOneRow() {
        OvertimeEntry entry = new OvertimeEntry();
        entry.setId(UUID.randomUUID());
        when(entries.findById(entry.getId())).thenReturn(Optional.of(entry));
        assertEquals(entry.getId(), service.update(entry.getId(), request).getId());
        assertEquals(LocalDate.of(2026, 6, 1), entry.getOvertimeMonth());
        service.delete(entry.getId());
        verify(entries).delete(entry);
    }

    @Test
    void missingRecordIsNotSilentlyDeleted() {
        assertThrows(OvertimeNotFoundException.class, () -> service.delete(UUID.randomUUID()));
    }
}
