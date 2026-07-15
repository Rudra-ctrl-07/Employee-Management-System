package com.yourname.ems.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
public class EmployeeDTO {

    private Long id;

    @NotBlank(message = "Name is required")
    private String name;

    private String department;

    @Positive(message = "Salary must be positive")
    private Double salary;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    public EmployeeDTO() {
    }

    public EmployeeDTO(Long id, String name, String department, Double salary, String email) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.salary = salary;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Double getSalary() {
        return salary;
    }

    public void setSalary(Double salary) {
        this.salary = salary;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}