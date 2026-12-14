package com.rayandev.businesstrip.services.impls;

import com.rayandev.businesstrip.dtos.employeeDto.CreateEmployeeRequestDto;
import com.rayandev.businesstrip.entites.Employee;
import com.rayandev.businesstrip.excpetions.EmployeeAlreadyExistsException;
import com.rayandev.businesstrip.mappers.EmployeeMapper;
import com.rayandev.businesstrip.repositories.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmployeeServiceImplTest {
    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeMapper employeeMapper;

    @InjectMocks
    private EmployeeServiceImpl employeeService;


    @Test
    void shouldThrowExceptionWhenEmployeeAlreadyExists() {
        // Arrange
        CreateEmployeeRequestDto request = new CreateEmployeeRequestDto();
        request.setEmployeeNumber("EMP-001");

        when(employeeRepository.existsByEmployeeNumber("EMP-001"))
                .thenReturn(true);

        // Act & Assert
        assertThrows(
                EmployeeAlreadyExistsException.class,
                () -> employeeService.createEmployee(request)
        );

        verify(employeeRepository, never()).save(any(Employee.class));
        verifyNoInteractions(employeeMapper);
    }
//
//    @Test
//    void shouldCreateEmployeeSuccessfully() {
//        // Arrange
//        CreateEmployeeRequestDto request = new CreateEmployeeRequestDto();
//        request.setEmployeeNumber("EMP-001");
//        request.setFirstName("FirstName");
//        request.setLastName("LastName");
//        request.setPhoneNumber("0595654146");
//
//        Employee employee = new Employee();
//        employee.setEmployeeNumber("EMP-001");
//        employee.setFirstName("FirstName");
//        employee.setLastName("LastName");
//        employee.setPhoneNumber("0595654146");
//
//        when(employeeRepository.existsByEmployeeNumber("EMP-001"))
//                .thenReturn(false);
//
//        when(employeeMapper.toEntity(request))
//                .thenReturn(employee);
//
//        when(employeeRepository.save(employee))
//                .thenReturn(employee);
//
//        // Act
//        Employee result = employeeService.createEmployee(request);
//
//        // Assert
//        assertNotNull(result);
//        assertEquals("EMP-001", result.getEmployeeNumber());
//
//        verify(employeeRepository).save(employee);
//        verify(employeeMapper).toEntity(request);
//    }

}
