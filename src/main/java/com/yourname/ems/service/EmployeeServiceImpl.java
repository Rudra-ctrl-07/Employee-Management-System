package com.yourname.ems.service;

import com.yourname.ems.dto.EmployeeDTO;
import com.yourname.ems.exception.EmployeeAlreadyExistsException;
import com.yourname.ems.exception.EmployeeNotFoundException;
import com.yourname.ems.model.Employee;
import com.yourname.ems.repository.EmployeeRepository;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, ModelMapper modelMapper) {
        this.employeeRepository = employeeRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public EmployeeDTO createEmployee(EmployeeDTO employeeDTO) {
        // Guard against duplicate emails (the DB also enforces uniqueness, but this
        // gives a friendlier, well-typed error instead of a raw SQL exception)
        employeeRepository.findByEmail(employeeDTO.getEmail())
                .ifPresent(existing -> {
                    throw new EmployeeAlreadyExistsException(
                            "An employee with email " + employeeDTO.getEmail() + " already exists");
                });

        // Convert DTO to Entity
        Employee employee = modelMapper.map(employeeDTO, Employee.class);
        // Ensure we don't accidentally reuse a client-supplied id
        employee.setId(null);
        // Save employee
        Employee savedEmployee = employeeRepository.save(employee);
        // Convert Entity to DTO and return
        return modelMapper.map(savedEmployee, EmployeeDTO.class);
    }

    @Override
    public EmployeeDTO getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with id: " + id));
        return modelMapper.map(employee, EmployeeDTO.class);
    }

    @Override
    public List<EmployeeDTO> getAllEmployees() {
        List<Employee> employees = employeeRepository.findAll();
        return employees.stream()
                .map(employee -> modelMapper.map(employee, EmployeeDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public EmployeeDTO updateEmployee(Long id, EmployeeDTO employeeDTO) {
        // Check if employee exists
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with id: " + id));

        // If the email is changing, make sure it isn't already used by someone else
        employeeRepository.findByEmail(employeeDTO.getEmail())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new EmployeeAlreadyExistsException(
                            "An employee with email " + employeeDTO.getEmail() + " already exists");
                });

        // Update fields
        existingEmployee.setName(employeeDTO.getName());
        existingEmployee.setDepartment(employeeDTO.getDepartment());
        existingEmployee.setSalary(employeeDTO.getSalary());
        existingEmployee.setEmail(employeeDTO.getEmail());

        // Save updated employee
        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        return modelMapper.map(updatedEmployee, EmployeeDTO.class);
    }

    @Override
    public void deleteEmployee(Long id) {
        // Check if employee exists
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with id: " + id));
        // Delete employee
        employeeRepository.deleteById(id);
    }
}