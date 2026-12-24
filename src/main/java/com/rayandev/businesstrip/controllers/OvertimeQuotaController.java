package com.rayandev.businesstrip.controllers;

import com.rayandev.businesstrip.dtos.overtimeDto.CreateOvertimeQuotaRequestDto;
import com.rayandev.businesstrip.dtos.overtimeDto.OvertimeQuotaResponseDto;
import com.rayandev.businesstrip.services.OvertimeQuotaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/overtime/quotas")
@RequiredArgsConstructor
public class OvertimeQuotaController {
    private final OvertimeQuotaService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OvertimeQuotaResponseDto create(@Valid @RequestBody CreateOvertimeQuotaRequestDto request) {
        return service.createQuota(request);
    }

    @GetMapping("/{year}")
    public OvertimeQuotaResponseDto get(@PathVariable("year") Integer year) {
        return service.getQuotaByYear(year);
    }
}
