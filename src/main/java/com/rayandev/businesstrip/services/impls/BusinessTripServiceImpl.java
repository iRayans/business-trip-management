package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.businessTripDto.*;
import com.rayandev.businesstrip.entites.BusinessTrip;
import com.rayandev.businesstrip.entites.enums.BusinessTripStatusEnum;
import com.rayandev.businesstrip.entites.enums.LocationTypeEnum;
import com.rayandev.businesstrip.excpetions.*;
import com.rayandev.businesstrip.mappers.BusinessTripMapper;
import com.rayandev.businesstrip.repositories.BusinessTripRepository;
import com.rayandev.businesstrip.services.BusinessTripService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BusinessTripServiceImpl implements BusinessTripService {
    private final BusinessTripRepository businessTripRepository;
    private final BusinessTripMapper businessTripMapper;

    @Override
    public BusinessTripResponseDto createBusinessTrip(CreateBusinessTripRequestDto createBusinessTripRequestDto) {
        if (businessTripRepository.existsByDecisionNumber(createBusinessTripRequestDto.getDecisionNumber())) {
            throw new DecisionNumberAlreadyExistsException("Decision Number already exists");
        }
        BusinessTrip businessTrip = businessTripMapper.toEntity(createBusinessTripRequestDto);
        businessTrip.setStatus(BusinessTripStatusEnum.SCHEDULED);
        validateTripDates(createBusinessTripRequestDto.getStartDate(), createBusinessTripRequestDto.getEndDate());


        BusinessTrip savedTrip = businessTripRepository.save(businessTrip);
        log.info("Business trip created: tripId={}, type={}", savedTrip.getId(), savedTrip.getType());
        return businessTripMapper.toDto(savedTrip);
    }

    @Override
    public Page<BusinessTripResponseDto> getBusinessTrips(String search, LocationTypeEnum type, Pageable pageable) {
        search = search == null ? "" : search.trim();
        return businessTripRepository
                .searchBusinessTrips(search, type, pageable)
                .map(businessTripMapper::toDto);
    }

    @Override
    public BusinessTripResponseDto getBusinessTripById(UUID id) {
        BusinessTrip businessTrip = getBusinessTrip(id);
        return businessTripMapper.toDto(businessTrip);
    }

    @Override
    @Transactional
    public BusinessTripResponseDto updateBusinessTrip(UUID id, UpdateBusinessTripRequestDto dto) {

        BusinessTrip existingTrip = getBusinessTrip(id);

        if (existingTrip.getStatus() != BusinessTripStatusEnum.SCHEDULED) {
            throw new InvalidTripStatusException(
                    "Only scheduled business trips can be updated"
            );
        }


        validateTripDates(dto.getStartDate(), dto.getEndDate());

        businessTripMapper.updateEntity(dto, existingTrip);

        businessTripRepository.flush();

        log.info("Business trip updated: tripId={}", id);
        return businessTripMapper.toDto(existingTrip);
    }

    @Override
    @Transactional
    public void startTrip(UUID id, StartBusinessTripRequestDto dto) {
        BusinessTrip businessTrip = getBusinessTrip(id);

        if (businessTrip.getStatus() != BusinessTripStatusEnum.SCHEDULED) {
            throw new InvalidTripStatusException(
                    "Only scheduled trips can be started"
            );
        }

        if (businessTripRepository.existsConflictingOngoingTrip(id)) {
            throw new EmployeePartOfOngoingTripException(
                    "Cannot start this trip because one or more assigned employees "
                            + "are currently participating in another ongoing trip"
            );
        }

        businessTrip.setActualStartDate(dto.getActualStartDate());
        businessTrip.setStatus(BusinessTripStatusEnum.IN_PROGRESS);
        log.info("Business trip started: tripId={}", id);
    }

    @Override
    @Transactional
    public void completeTrip(UUID id, CompleteBusinessTripRequestDto dto) {
        BusinessTrip businessTrip = getBusinessTrip(id);

        if (businessTrip.getStatus() != BusinessTripStatusEnum.IN_PROGRESS) {
            throw new InvalidTripStatusException(
                    "Only in-progress trips can be completed"
            );
        }

        validateTripDates(
                businessTrip.getActualStartDate(),
                dto.getActualEndDate()
        );

        businessTrip.setActualEndDate(dto.getActualEndDate());
        businessTrip.setStatus(BusinessTripStatusEnum.COMPLETED);
        log.info("Business trip completed: tripId={}", id);
    }

    private BusinessTrip getBusinessTrip(UUID id) {
        return businessTripRepository.findById(id)
                .orElseThrow(() -> new BusinessTripNotFoundException("BusinessTrip not found"));

    }

    private void validateTripDates(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null
                && endDate.isBefore(startDate)) {
            throw new InvalidTripDateException(
                    "End date cannot be before start date"
            );
        }
    }
}
