package com.rayandev.businesstrip.services;

import com.rayandev.businesstrip.dtos.overtimeDto.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;
import java.util.List;

public interface OvertimeService {
    Page<OvertimeEmployeeDto> candidates(String search, Pageable pageable);
    Page<OvertimeResponseDto> search(OvertimeFilterDto filter, Pageable pageable);
    OvertimeResponseDto get(UUID id);
    OvertimeResponseDto create(OvertimeRequestDto request);
    List<OvertimeResponseDto> createBatch(OvertimeBatchRequestDto request);
    OvertimeResponseDto update(UUID id, OvertimeRequestDto request);
    void delete(UUID id);
}
