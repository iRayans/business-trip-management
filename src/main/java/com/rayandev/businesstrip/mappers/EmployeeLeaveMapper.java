package com.rayandev.businesstrip.mappers;

import com.rayandev.businesstrip.dtos.leaveDto.CreateEmployeeLeaveRequestDto;
import com.rayandev.businesstrip.dtos.leaveDto.EmployeeLeaveResponseDto;
import com.rayandev.businesstrip.dtos.leaveDto.UpdateEmployeeLeaveRequestDto;
import com.rayandev.businesstrip.entites.EmployeeLeave;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface EmployeeLeaveMapper {

    EmployeeLeave toEntity(CreateEmployeeLeaveRequestDto dto);

    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "employeeNumber", source = "employee.employeeNumber")
    @Mapping(target = "firstName", source = "employee.firstName")
    @Mapping(target = "lastName", source = "employee.lastName")
    EmployeeLeaveResponseDto toDto(EmployeeLeave entity);

    void updateEntity(UpdateEmployeeLeaveRequestDto dto, @MappingTarget EmployeeLeave entity);
}