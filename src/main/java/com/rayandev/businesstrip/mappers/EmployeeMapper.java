package com.rayandev.businesstrip.mappers;

import com.rayandev.businesstrip.dtos.employeeDto.CreateEmployeeRequestDto;
import com.rayandev.businesstrip.dtos.employeeDto.EmployeeResponseDto;
import com.rayandev.businesstrip.dtos.employeeDto.UpdateEmployeeRequestDto;
import com.rayandev.businesstrip.entites.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface EmployeeMapper {

    Employee toEntity(CreateEmployeeRequestDto dto);

    EmployeeResponseDto toDto(Employee employee);

    List<EmployeeResponseDto> toDtoList(List<Employee> employee);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "employeeNumber", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(
            UpdateEmployeeRequestDto dto,
            @MappingTarget Employee employee
    );
}
