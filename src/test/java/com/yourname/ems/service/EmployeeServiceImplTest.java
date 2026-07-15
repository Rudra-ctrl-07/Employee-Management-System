package com.yourname.ems.service;

import com.yourname.ems.dto.EmployeeDTO;
import com.yourname.ems.exception.EmployeeAlreadyExistsException;
import com.yourname.ems.exception.EmployeeNotFoundException;
import com.yourname.ems.model.Employee;
import com.yourname.ems.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    private final ModelMapper modelMapper = new ModelMapper();

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private Employee employee;
    private EmployeeDTO employeeDTO;

    @BeforeEach
    void setUp() {
        employeeService = new EmployeeServiceImpl(employeeRepository, modelMapper);

        employee = new Employee(1L, "John Doe", "Engineering", 75000.0, "john.doe@example.com");
        employeeDTO = new EmployeeDTO(null, "John Doe", "Engineering", 75000.0, "john.doe@example.com");
    }

    @Test
    void createEmployee_savesAndReturnsDto_whenEmailIsUnique() {
        when(employeeRepository.findByEmail(employeeDTO.getEmail())).thenReturn(Optional.empty());
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        EmployeeDTO result = employeeService.createEmployee(employeeDTO);

        assertNotNull(result);
        assertEquals("John Doe", result.getName());
        assertEquals(1L, result.getId());
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void createEmployee_throws_whenEmailAlreadyExists() {
        when(employeeRepository.findByEmail(employeeDTO.getEmail())).thenReturn(Optional.of(employee));

        assertThrows(EmployeeAlreadyExistsException.class,
                () -> employeeService.createEmployee(employeeDTO));

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void getEmployeeById_returnsDto_whenFound() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        EmployeeDTO result = employeeService.getEmployeeById(1L);

        assertEquals("john.doe@example.com", result.getEmail());
    }

    @Test
    void getEmployeeById_throws_whenNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class,
                () -> employeeService.getEmployeeById(99L));
    }

    @Test
    void getAllEmployees_returnsMappedList() {
        when(employeeRepository.findAll()).thenReturn(List.of(employee));

        List<EmployeeDTO> result = employeeService.getAllEmployees();

        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getName());
    }

    @Test
    void updateEmployee_updatesFields_whenFound() {
        EmployeeDTO updateDto = new EmployeeDTO(null, "Jane Doe", "Sales", 80000.0, "john.doe@example.com");

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.findByEmail(updateDto.getEmail())).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        EmployeeDTO result = employeeService.updateEmployee(1L, updateDto);

        assertEquals("Jane Doe", result.getName());
        assertEquals("Sales", result.getDepartment());
    }

    @Test
    void updateEmployee_throws_whenNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class,
                () -> employeeService.updateEmployee(99L, employeeDTO));
    }

    @Test
    void updateEmployee_throws_whenEmailTakenByAnotherEmployee() {
        Employee other = new Employee(2L, "Other Person", "HR", 60000.0, "taken@example.com");
        EmployeeDTO updateDto = new EmployeeDTO(null, "John Doe", "Engineering", 75000.0, "taken@example.com");

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.findByEmail("taken@example.com")).thenReturn(Optional.of(other));

        assertThrows(EmployeeAlreadyExistsException.class,
                () -> employeeService.updateEmployee(1L, updateDto));

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void deleteEmployee_deletes_whenFound() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(1L);

        verify(employeeRepository).deleteById(1L);
    }

    @Test
    void deleteEmployee_throws_whenNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class,
                () -> employeeService.deleteEmployee(99L));

        verify(employeeRepository, never()).deleteById(any());
    }
}
