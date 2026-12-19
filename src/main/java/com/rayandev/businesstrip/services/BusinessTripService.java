package com.rayandev.businesstrip.services;

import com.rayandev.businesstrip.dtos.businessTripDto.*;
import com.rayandev.businesstrip.entites.enums.BusinessTripTypeEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface BusinessTripService {

    BusinessTripResponseDto createBusinessTrip(CreateBusinessTripRequestDto createBusinessTripRequestDto);

    Page<BusinessTripResponseDto> getBusinessTrips(String search, BusinessTripTypeEnum type, Pageable pageable);

    BusinessTripResponseDto getBusinessTripById(UUID id);

    BusinessTripResponseDto updateBusinessTrip(UUID id, UpdateBusinessTripRequestDto dto);

    void startTrip(UUID id, StartBusinessTripRequestDto dto);

    void completeTrip(UUID id, CompleteBusinessTripRequestDto dto);

}
