package com.rayandev.businesstrip.mappers;

import com.rayandev.businesstrip.dtos.employeeDto.EmployeesAssignedToTripDto;
import com.rayandev.businesstrip.entites.BusinessTrip;
import com.rayandev.businesstrip.entites.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        uses = {BusinessTripMapper.class, EmployeeMapper.class},
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface TripAssignmentMapper {

    @Mapping(target = "businessTripResponseDto", source = "businessTrip")
    EmployeesAssignedToTripDto toDto(
            BusinessTrip businessTrip,
            List<Employee> employees
    );
}
