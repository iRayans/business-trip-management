package com.rayandev.businesstrip.controllers;

import com.rayandev.businesstrip.dtos.overtimeDto.*;
import com.rayandev.businesstrip.services.OvertimePdfExportService;
import com.rayandev.businesstrip.services.OvertimeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/overtime")
@RequiredArgsConstructor
public class OvertimeController {
    private final OvertimeService overtimeService;
    private final OvertimePdfExportService overtimePdfExportService;

    @GetMapping
    public Page<OvertimeResponseDto> search(@Valid @ModelAttribute OvertimeFilterDto filter, Pageable pageable) {
        return overtimeService.search(filter, pageable);
    }

    @GetMapping("/employees")
    public Page<OvertimeEmployeeDto> candidates(@RequestParam(defaultValue = "") String search, Pageable pageable) {
        return overtimeService.candidates(search, pageable);
    }

    @GetMapping("/{id}")
    public OvertimeResponseDto get(@PathVariable UUID id) {
        return overtimeService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OvertimeResponseDto create(@Valid @RequestBody OvertimeRequestDto request) {
        return overtimeService.create(request);
    }

    @PutMapping("/{id}")
    public OvertimeResponseDto update(@PathVariable UUID id, @Valid @RequestBody OvertimeRequestDto request) {
        return overtimeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        overtimeService.delete(id);
    }

    @PostMapping("/batch")
    @ResponseStatus(HttpStatus.CREATED)
    public List<OvertimeResponseDto> createBatch(@Valid @RequestBody OvertimeBatchRequestDto request) {
        return overtimeService.createBatch(request);
    }

    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> export(@Valid @ModelAttribute OvertimeFilterDto filter) {
        LocalDate todayDate = LocalDate.now();
        return ResponseEntity.ok().cacheControl(CacheControl.noStore())
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename("overtime" + todayDate + ".pdf").build().toString())
                .body(overtimePdfExportService.export(filter));
    }
}
