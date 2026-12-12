package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.BusinessTripResponseDto;
import com.rayandev.businesstrip.dtos.CreateBusinessTripRequestDto;
import com.rayandev.businesstrip.dtos.UpdateBusinessTripRequestDto;
import com.rayandev.businesstrip.entites.BusinessTrip;
import com.rayandev.businesstrip.entites.enums.BusinessTripStatusEnum;
import com.rayandev.businesstrip.excpetions.BusinessTripNotFoundException;
import com.rayandev.businesstrip.excpetions.InvalidTripDateException;
import com.rayandev.businesstrip.excpetions.InvalidTripStatusException;
import com.rayandev.businesstrip.mappers.BusinessTripMapper;
import com.rayandev.businesstrip.repositories.BusinessTripRepository;
import com.rayandev.businesstrip.services.BusinessTripService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BusinessTripServiceImpl implements BusinessTripService {
    private final BusinessTripRepository businessTripRepository;
    private final BusinessTripMapper businessTripMapper;

    @Override
    public BusinessTripResponseDto createBusinessTrip(CreateBusinessTripRequestDto createBusinessTripRequestDto) {
        BusinessTrip businessTrip = businessTripMapper.toEntity(createBusinessTripRequestDto);
        businessTrip.setStatus(BusinessTripStatusEnum.SCHEDULED);
        validateTripDates(createBusinessTripRequestDto.getStartDate(), createBusinessTripRequestDto.getEndDate());

        BusinessTrip savedTrip = businessTripRepository.save(businessTrip);
        return businessTripMapper.toDto(savedTrip);
    }

    @Override
    public Page<BusinessTripResponseDto> getBusinessTrips(Pageable pageable) {
        return businessTripRepository.findAll(pageable).map(businessTripMapper::toDto);
    }

    @Override
    public BusinessTripResponseDto getBusinessTripById(UUID id) {
        BusinessTrip businessTrip = getBusinessTrip(id);
        return businessTripMapper.toDto(businessTrip);
    }

    @Override
    @Transactional
    public BusinessTripResponseDto updateBusinessTrip(
            UUID id, UpdateBusinessTripRequestDto dto) {

        BusinessTrip existingTrip = getBusinessTrip(id);

        if (existingTrip.getStatus() != BusinessTripStatusEnum.SCHEDULED) {
            throw new InvalidTripStatusException(
                    "Only scheduled business trips can be updated"
            );
        }

        validateTripDates(dto.getStartDate(), dto.getEndDate());

        businessTripMapper.updateEntity(dto, existingTrip);

        businessTripRepository.flush();

        return businessTripMapper.toDto(existingTrip);
    }

    private BusinessTrip getBusinessTrip(UUID id) {

        return businessTripRepository.findById(id)
                .orElseThrow(() -> new BusinessTripNotFoundException("BusinessTrip not found"));

    }

    private void validateTripDates(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new InvalidTripDateException(
                    "End date cannot be before start date"
            );
        }
    }
}
