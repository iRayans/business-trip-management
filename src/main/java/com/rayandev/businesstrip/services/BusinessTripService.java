package com.rayandev.businesstrip.services;

import com.rayandev.businesstrip.dtos.BusinessTripResponseDto;
import com.rayandev.businesstrip.dtos.CreateBusinessTripRequestDto;
import com.rayandev.businesstrip.dtos.UpdateBusinessTripRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface BusinessTripService {

    BusinessTripResponseDto createBusinessTrip(CreateBusinessTripRequestDto createBusinessTripRequestDto);

    Page<BusinessTripResponseDto> getBusinessTrips(Pageable pageable);

    BusinessTripResponseDto getBusinessTripById(UUID id);

    BusinessTripResponseDto updateBusinessTrip(
            UUID id, UpdateBusinessTripRequestDto dto);

}
