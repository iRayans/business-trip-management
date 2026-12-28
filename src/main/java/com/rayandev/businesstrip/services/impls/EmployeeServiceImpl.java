package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.employeeDto.CreateEmployeeRequestDto;
import com.rayandev.businesstrip.dtos.employeeDto.EmployeeResponseDto;
import com.rayandev.businesstrip.dtos.employeeDto.UpdateEmployeeRequestDto;
import com.rayandev.businesstrip.entites.Employee;
import com.rayandev.businesstrip.excpetions.EmployeeAlreadyExistsException;
import com.rayandev.businesstrip.excpetions.EmployeeNotFoundException;
import com.rayandev.businesstrip.mappers.EmployeeMapper;
import com.rayandev.businesstrip.repositories.EmployeeRepository;
import com.rayandev.businesstrip.services.EmployeeService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;


    @Override
    public EmployeeResponseDto createEmployee(CreateEmployeeRequestDto employeeDto) {
        String employeeNumber = "EMP-" + employeeDto.getEmployeeNumber();
        if (employeeRepository.existsByEmployeeNumber(employeeDto.getEmployeeNumber())) {
            throw new EmployeeAlreadyExistsException("Employee already exists");
        }
        Employee employee = employeeMapper.toEntity(employeeDto);
        employee.setEmployeeNumber(employeeNumber);
        employeeRepository.save(employee);
        log.info("Employee created: employeeId={}, type={}", employee.getId(), employee.getEmployeeType());
        return employeeMapper.toDto(employee);
    }

    @Override
    public Page<EmployeeResponseDto> getEmployees(String search, Pageable pageable) {
        if (search != null && !search.isBlank()) {
            return employeeRepository.searchEmployees(search.strip(), pageable)
                    .map(employeeMapper::toDto);
        }

        return employeeRepository.findAll(pageable)
                .map(employeeMapper::toDto);
    }
    
    @Override
    public EmployeeResponseDto getEmployee(UUID id) {
        Employee employee = findEmployeeById(id);
        return employeeMapper.toDto(employee);
    }

    @Override
    @Transactional
    public EmployeeResponseDto updateEmployee(UUID id, UpdateEmployeeRequestDto employeeDto) {
        Employee existingEmp = findEmployeeById(id);
        boolean wasActive = existingEmp.isActive();

        existingEmp.setFirstName(employeeDto.getFirstName());
        existingEmp.setLastName(employeeDto.getLastName());
        existingEmp.setPhoneNumber(employeeDto.getPhoneNumber());
        existingEmp.setActive(employeeDto.getIsActive());
        employeeMapper.updateEntity(employeeDto, existingEmp);

        employeeMapper.updateEntity(employeeDto, existingEmp);
        employeeRepository.flush();

        log.info("Employee updated: employeeId={}", id);
        if (wasActive != existingEmp.isActive()) {
            log.info("Employee {}: employeeId={}", existingEmp.isActive() ? "activated" : "deactivated", id);
        }

        return employeeMapper.toDto(existingEmp);
    }


    private Employee findEmployeeById(UUID id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee with id:" + id + " not found"));
        return employee;
    }
}
