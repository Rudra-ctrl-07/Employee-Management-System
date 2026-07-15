package com.yourname.ems.repository;

import com.yourname.ems.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    // Spring Data JPA will provide basic CRUD operations

    // Used to enforce email uniqueness at the application level
    Optional<Employee> findByEmail(String email);
}