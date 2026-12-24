package com.rayandev.businesstrip.services;

import com.rayandev.businesstrip.dtos.overtimeDto.CreateOvertimeQuotaRequestDto;
import com.rayandev.businesstrip.dtos.overtimeDto.OvertimeQuotaResponseDto;

import java.time.LocalDate;
import java.util.List;

public interface OvertimeQuotaService {

    OvertimeQuotaResponseDto createQuota(CreateOvertimeQuotaRequestDto request);

    OvertimeQuotaResponseDto getQuotaByYear(Integer year);

    void validateSeatAvailability(List<LocalDate> requestedDates, LocalDate currentOvertimeMonth);
}