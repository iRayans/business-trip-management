package com.rayandev.businesstrip.mappers;

import com.rayandev.businesstrip.dtos.overtimeDto.OvertimeEmployeeDto;
import com.rayandev.businesstrip.dtos.overtimeDto.OvertimeResponseDto;
import com.rayandev.businesstrip.entites.Employee;
import com.rayandev.businesstrip.entites.OvertimeEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface OvertimeMapper {
    @Mapping(target = "employeeId", source = "id")
    @Mapping(target = "employeeName", source = "employee")
    OvertimeEmployeeDto toEmployeeDto(Employee employee);

    @Mapping(target = "employeeId", source = "employee.id")
    @Mapping(target = "employeeNumber", source = "employee.employeeNumber")
    @Mapping(target = "employeeName", source = "employee")
    @Mapping(target = "year", expression = "java(entry.getOvertimeMonth().getYear())")
    @Mapping(target = "month", expression = "java(entry.getOvertimeMonth().getMonthValue())")
    OvertimeResponseDto toDto(OvertimeEntry entry);

    default String fullName(Employee employee) {
        return employee.getFirstName() + " " + employee.getLastName();
    }
}
