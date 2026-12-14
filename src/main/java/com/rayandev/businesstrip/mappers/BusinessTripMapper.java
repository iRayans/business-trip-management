package com.rayandev.businesstrip.mappers;

import com.rayandev.businesstrip.dtos.businessTripDto.BusinessTripResponseDto;
import com.rayandev.businesstrip.dtos.businessTripDto.CreateBusinessTripRequestDto;
import com.rayandev.businesstrip.dtos.businessTripDto.UpdateBusinessTripRequestDto;
import com.rayandev.businesstrip.entites.BusinessTrip;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface BusinessTripMapper {

    BusinessTripResponseDto toDto(BusinessTrip businessTrip);

    BusinessTrip toEntity(CreateBusinessTripRequestDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(
            UpdateBusinessTripRequestDto dto,
            @MappingTarget BusinessTrip businessTrip
    );

}
