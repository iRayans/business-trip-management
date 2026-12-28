package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.TripAssignmentDto.CreateTripAssignmentRequestDto;
import com.rayandev.businesstrip.dtos.employeeDto.EmployeesAssignedToTripDto;
import com.rayandev.businesstrip.entites.BusinessTrip;
import com.rayandev.businesstrip.entites.Employee;
import com.rayandev.businesstrip.entites.EmployeeBusinessTripId;
import com.rayandev.businesstrip.entites.TripAssignment;
import com.rayandev.businesstrip.entites.enums.BusinessTripStatusEnum;
import com.rayandev.businesstrip.excpetions.*;
import com.rayandev.businesstrip.mappers.TripAssignmentMapper;
import com.rayandev.businesstrip.repositories.BusinessTripRepository;
import com.rayandev.businesstrip.repositories.EmployeeRepository;
import com.rayandev.businesstrip.repositories.TripAssignmentRepository;
import com.rayandev.businesstrip.services.TripAssignmentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TripAssignmentServiceImpl implements TripAssignmentService {
    private final TripAssignmentRepository tripAssignmentRepository;
    private final BusinessTripRepository businessTripRepository;
    private final EmployeeRepository employeeRepository;
    private final TripAssignmentMapper tripAssignmentMapper;


    @Override
    @Transactional
    public void assignTrip(CreateTripAssignmentRequestDto requestDto) {
        List<Employee> employees = getEmployees(requestDto.getEmployeeIds());
        BusinessTrip businessTrip = getBusinessTrip(requestDto.getBusinessTripId());


        if (employees.size() != requestDto.getEmployeeIds().size()) {
            throw new EmployeeNotFoundException(
                    "One or more employees were not found");
        }

        if (employees.stream().anyMatch(emp -> !emp.isActive())) {
            throw new EmployeeNotActiveException("Inactive employee found");
        }

        if (businessTrip.getStatus() != BusinessTripStatusEnum.SCHEDULED) {
            throw new InvalidTripStatusException(
                    "Employees can only be assigned to scheduled trips");
        }

        List<TripAssignment> assignments = new ArrayList<>();

        for (Employee employee : employees) {
            TripAssignment tripAssignment = new TripAssignment();
            tripAssignment.setEmployee(employee);
            tripAssignment.setBusinessTrip(businessTrip);


            EmployeeBusinessTripId assignmentId =
                    new EmployeeBusinessTripId(employee.getId(), requestDto.getBusinessTripId());

            if (tripAssignmentRepository.existsById(assignmentId)) {
                throw new TripAssignmentAlreadyExistsException(
                        "Employee is already assigned to this trip"
                );
            }
            tripAssignment.setId(assignmentId);
            assignments.add(tripAssignment);

        }
        tripAssignmentRepository.saveAll(assignments);
        for (Employee employee : employees) {
            log.info("Employee assigned to trip: employeeId={}, tripId={}",
                    employee.getId(), requestDto.getBusinessTripId());
        }

    }

    @Override
    public EmployeesAssignedToTripDto findEmployeesByBusinessTripId(UUID businessTripId) {
        List<Employee> employees = tripAssignmentRepository.findEmployeesByBusinessTripId(businessTripId);
        BusinessTrip businessTrip = getBusinessTrip(businessTripId);

        return tripAssignmentMapper.toDto(businessTrip, employees);
    }

    @Override
    @Transactional
    public void removeEmployeeFromTrip(UUID employeeId, UUID businessTripId) {
        Employee employee = findEmployeeById(employeeId);
        BusinessTrip businessTrip = getBusinessTrip(businessTripId);

        EmployeeBusinessTripId employeeBusinessTripId = new EmployeeBusinessTripId(employee.getId(), businessTrip.getId());

        if (!tripAssignmentRepository.existsById(employeeBusinessTripId)) {
            throw new TripAssignmentNotFoundException("Employee is not assigned to this business trip");
        }
        if (businessTrip.getStatus() != BusinessTripStatusEnum.SCHEDULED) {
            throw new InvalidTripStatusException(
                    "Employees can only be removed from scheduled trips");
        }
        tripAssignmentRepository.deleteById(employeeBusinessTripId);
        log.info("Employee removed from trip: employeeId={}, tripId={}", employeeId, businessTripId);

    }

    private List<Employee> getEmployees(Set<UUID> employeeId) {
        return employeeRepository.findAllById(employeeId);
    }

    private BusinessTrip getBusinessTrip(UUID businessTripId) {
        return businessTripRepository.findById(businessTripId).orElseThrow(() -> new BusinessTripNotFoundException("Business Trip not found"));
    }

    private Employee findEmployeeById(UUID id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee with id:" + id + " not found"));
        return employee;
    }

}
