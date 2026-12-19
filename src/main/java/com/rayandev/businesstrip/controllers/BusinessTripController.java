package com.rayandev.businesstrip.controllers;

import com.rayandev.businesstrip.dtos.businessTripDto.*;
import com.rayandev.businesstrip.entites.enums.BusinessTripTypeEnum;
import com.rayandev.businesstrip.services.BusinessTripPdfExportService;
import com.rayandev.businesstrip.services.BusinessTripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/trips")
@RequiredArgsConstructor
public class BusinessTripController {

    private final BusinessTripService businessTripService;
    private final BusinessTripPdfExportService businessTripPdfExportService;

    @PostMapping
    public ResponseEntity<BusinessTripResponseDto> createBusinessTrip(@Valid @RequestBody CreateBusinessTripRequestDto createBusinessTripRequestDto) {
        BusinessTripResponseDto businessTripResponseDto = businessTripService.createBusinessTrip(createBusinessTripRequestDto);

        return new ResponseEntity<>(businessTripResponseDto, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<BusinessTripResponseDto>> getBusinessTrips(Pageable pageable, @RequestParam(required = false) BusinessTripTypeEnum type, @RequestParam(required = false) String search) {

        return ResponseEntity.ok(businessTripService.getBusinessTrips(search, type, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BusinessTripResponseDto> getBusinessTrip(@PathVariable UUID id) {
        return ResponseEntity.ok(businessTripService.getBusinessTripById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BusinessTripResponseDto> updateBusinessTrip(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateBusinessTripRequestDto dto) {

        return ResponseEntity.ok(
                businessTripService.updateBusinessTrip(id, dto)
        );
    }

    @PatchMapping("/{id}/start")
    public ResponseEntity<Void> startBusinessTrip(@PathVariable UUID id, @Valid @RequestBody StartBusinessTripRequestDto dto) {
        businessTripService.startTrip(id, dto);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<Void> completeBusinessTrip(@PathVariable UUID id, @Valid @RequestBody CompleteBusinessTripRequestDto dto) {
        businessTripService.completeTrip(id, dto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{tripId}/export/pdf")
    public ResponseEntity<byte[]> exportBusinessTripPdf(@PathVariable UUID tripId) {
        byte[] pdf = businessTripPdfExportService.exportBusinessTrip(tripId);

        String filename = "business-trip-" + tripId + ".pdf";

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(pdf.length)
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename(filename)
                                .build()
                                .toString()
                )
                .body(pdf);
    }

}
